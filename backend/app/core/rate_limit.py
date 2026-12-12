import json
import hashlib
import ipaddress
from collections import deque
from functools import lru_cache
from math import ceil
from threading import Lock
import time
from typing import Deque

from fastapi import Request
from redis.asyncio import Redis

from app.core.config import settings
from app.core.events import RATE_LIMITED, record_event
from app.core.exceptions import ApiException


class SlidingWindowLimiter:
    def __init__(self) -> None:
        # This store is per-process; multiple instances need a shared store such as Redis or Mongo.
        self._attempts: dict[tuple[str, ...], Deque[float]] = {}
        self._lock = Lock()

    def check(self, key: tuple[str, ...], limit: int, window_seconds: int) -> None:
        now = time.monotonic()
        with self._lock:
            attempts = self._attempts.setdefault(key, deque())
            cutoff = now - window_seconds
            while attempts and attempts[0] <= cutoff:
                attempts.popleft()

            if len(attempts) >= limit:
                retry_after = max(1, ceil(window_seconds - (now - attempts[0])))
                raise ApiException(
                    status_code=429,
                    code="RATE_LIMITED",
                    message="Too many requests",
                    headers={"Retry-After": str(retry_after)},
                )

            attempts.append(now)

    def reset(self) -> None:
        with self._lock:
            self._attempts.clear()


_REDIS_RATE_LIMIT_SCRIPT = """
for index, key in ipairs(KEYS) do
    local count = redis.call('INCR', key)
    if count == 1 then
        redis.call('EXPIRE', key, tonumber(ARGV[1]))
    end
    local limit = tonumber(ARGV[index + 1])
    if count > limit then
        return {index, redis.call('TTL', key)}
    end
end
return {0, 0}
"""


class RateLimiter:
    def __init__(self) -> None:
        self._redis: Redis | None = None
        self._fallback = SlidingWindowLimiter()

    def set_redis(self, client: Redis | None) -> None:
        self._redis = client
        self._fallback.reset()

    async def check_many(
        self,
        checks: list[tuple[tuple[str, ...], int]],
        window_seconds: int,
    ) -> None:
        if self._redis is None:
            for key, limit in checks:
                self._fallback.check(key, limit, window_seconds)
            return

        keys = ["skillpilot:ratelimit:" + ":".join(key) for key, _ in checks]
        limits = [limit for _, limit in checks]
        try:
            result = await self._redis.eval(
                _REDIS_RATE_LIMIT_SCRIPT,
                len(keys),
                *keys,
                window_seconds,
                *limits,
            )
        except Exception as exc:
            raise ApiException(
                status_code=503,
                code="RATE_LIMITER_UNAVAILABLE",
                message="Request throttling is temporarily unavailable",
            ) from exc

        violated_index, retry_after = int(result[0]), int(result[1])
        if violated_index:
            raise ApiException(
                status_code=429,
                code="RATE_LIMITED",
                message="Too many requests",
                headers={"Retry-After": str(max(1, retry_after))},
            )

    def reset(self) -> None:
        self._fallback.reset()


rate_limiter = RateLimiter()


async def init_rate_limiter() -> None:
    if not settings.REDIS_URL:
        if settings.ENV == "prod":
            raise RuntimeError("REDIS_URL is required for production rate limiting")
        rate_limiter.set_redis(None)
        return

    redis_client = Redis.from_url(
        settings.REDIS_URL,
        decode_responses=True,
        socket_connect_timeout=1,
        socket_timeout=1,
    )
    try:
        await redis_client.ping()
    except Exception:
        await redis_client.aclose()
        raise RuntimeError("Redis connection failed; check REDIS_URL and service availability") from None
    rate_limiter.set_redis(redis_client)


async def close_rate_limiter() -> None:
    redis_client = rate_limiter._redis
    rate_limiter.set_redis(None)
    if redis_client is not None:
        await redis_client.aclose()


def _client_ip(request: Request) -> str:
    peer_ip = request.client.host if request.client is not None else "unknown"
    return resolve_client_ip(peer_ip, request.headers.get("x-forwarded-for", ""))


def resolve_client_ip(peer_ip: str, forwarded_for: str) -> str:
    try:
        peer = ipaddress.ip_address(peer_ip)
    except ValueError:
        return peer_ip

    trusted_networks = _trusted_proxy_networks()
    if not any(peer in network for network in trusted_networks):
        return str(peer)

    forwarded_ips = [value.strip() for value in forwarded_for.split(",") if value.strip()]
    for candidate in reversed(forwarded_ips):
        try:
            forwarded_ip = ipaddress.ip_address(candidate)
        except ValueError:
            continue
        if not any(forwarded_ip in network for network in trusted_networks):
            return str(forwarded_ip)
    return str(peer)


@lru_cache(maxsize=1)
def _trusted_proxy_networks() -> tuple[ipaddress.IPv4Network | ipaddress.IPv6Network, ...]:
    return tuple(ipaddress.ip_network(value, strict=False) for value in settings.TRUSTED_PROXY_IPS)


def _account_key(namespace: str, value: str) -> tuple[str, ...]:
    digest = hashlib.sha256(value.strip().encode("utf-8")).hexdigest()
    return namespace, "account", digest


async def _request_body(request: Request) -> dict[str, object]:
    try:
        body = await request.json()
    except (json.JSONDecodeError, UnicodeDecodeError, ValueError):
        return {}
    return body if isinstance(body, dict) else {}


async def _check_limits(
    limit_type: str,
    checks: list[tuple[tuple[str, ...], int]],
    window_seconds: int,
) -> None:
    try:
        await rate_limiter.check_many(checks, window_seconds)
    except ApiException as exc:
        if exc.status_code == 429:
            await record_event(RATE_LIMITED, metadata={"limit_type": limit_type})
        raise


async def limit_login(request: Request) -> None:
    body = await _request_body(request)
    email = body.get("email", "")
    email_key = email.strip().lower() if isinstance(email, str) else ""
    checks = [(('login', 'ip', _client_ip(request)), settings.LOGIN_RATE_LIMIT_PER_IP)]
    if email_key:
        checks.append((_account_key("login", email_key), settings.LOGIN_RATE_LIMIT))
    await _check_limits("login", checks, settings.LOGIN_RATE_WINDOW_SECONDS)


async def limit_register(request: Request) -> None:
    body = await _request_body(request)
    email = body.get("email", "")
    email_key = email.strip().lower() if isinstance(email, str) else ""
    checks = [(('register', 'ip', _client_ip(request)), settings.REGISTER_RATE_LIMIT)]
    if email_key:
        checks.append((_account_key("register", email_key), settings.REGISTER_RATE_LIMIT_PER_ACCOUNT))
    await _check_limits("register", checks, settings.REGISTER_RATE_WINDOW_SECONDS)


async def limit_refresh(request: Request) -> None:
    body = await _request_body(request)
    refresh_token = body.get("refresh_token", "")
    checks = [(('refresh', 'ip', _client_ip(request)), settings.REFRESH_RATE_LIMIT)]
    if isinstance(refresh_token, str) and refresh_token:
        checks.append((_account_key("refresh", refresh_token), settings.REFRESH_RATE_LIMIT_PER_ACCOUNT))
    await _check_limits("refresh", checks, settings.REFRESH_RATE_WINDOW_SECONDS)


async def ping_rate_limiter() -> None:
    if rate_limiter._redis is not None:
        await rate_limiter._redis.ping()