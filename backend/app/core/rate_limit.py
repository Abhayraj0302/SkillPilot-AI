import json
from collections import deque
from math import ceil
from threading import Lock
import time
from typing import Deque

from fastapi import Request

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


rate_limiter = SlidingWindowLimiter()


def _client_ip(request: Request) -> str:
    return request.client.host if request.client is not None else "unknown"


async def limit_login(request: Request) -> None:
    try:
        body = await request.json()
    except (json.JSONDecodeError, UnicodeDecodeError, ValueError):
        body = {}
    email = body.get("email", "") if isinstance(body, dict) else ""
    email_key = email.strip().lower() if isinstance(email, str) else ""
    try:
        rate_limiter.check(
            ("login", _client_ip(request), email_key),
            settings.LOGIN_RATE_LIMIT,
            settings.LOGIN_RATE_WINDOW_SECONDS,
        )
    except ApiException:
        await record_event(RATE_LIMITED, metadata={"limit_type": "login"})
        raise


async def limit_register(request: Request) -> None:
    try:
        rate_limiter.check(
            ("register", _client_ip(request)),
            settings.REGISTER_RATE_LIMIT,
            settings.REGISTER_RATE_WINDOW_SECONDS,
        )
    except ApiException:
        await record_event(RATE_LIMITED, metadata={"limit_type": "register"})
        raise


async def limit_refresh(request: Request) -> None:
    try:
        rate_limiter.check(
            ("refresh", _client_ip(request)),
            settings.REFRESH_RATE_LIMIT,
            settings.REFRESH_RATE_WINDOW_SECONDS,
        )
    except ApiException:
        await record_event(RATE_LIMITED, metadata={"limit_type": "refresh"})
        raise