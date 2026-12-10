import pytest
from fastapi import Request

from app.core import rate_limit
from app.core.config import settings
from app.core.exceptions import ApiException
from app.core.rate_limit import RateLimiter, _account_key, _client_ip


def make_request(peer_ip: str, forwarded_for: str | None = None) -> Request:
    headers = []
    if forwarded_for is not None:
        headers.append((b"x-forwarded-for", forwarded_for.encode("ascii")))
    return Request(
        {
            "type": "http",
            "method": "POST",
            "path": "/api/v1/auth/login",
            "headers": headers,
            "client": (peer_ip, 1234),
            "server": ("testserver", 80),
            "scheme": "http",
            "query_string": b"",
        }
    )


def test_untrusted_forwarded_for_header_is_ignored(monkeypatch: pytest.MonkeyPatch) -> None:
    monkeypatch.setattr(settings, "TRUSTED_PROXY_IPS", ["10.0.0.0/8"])
    rate_limit._trusted_proxy_networks.cache_clear()

    assert _client_ip(make_request("198.51.100.10", "203.0.113.1")) == "198.51.100.10"


def test_trusted_proxy_chain_resolves_first_untrusted_client(monkeypatch: pytest.MonkeyPatch) -> None:
    monkeypatch.setattr(settings, "TRUSTED_PROXY_IPS", ["10.0.0.0/8"])
    rate_limit._trusted_proxy_networks.cache_clear()

    assert _client_ip(make_request("10.1.0.2", "203.0.113.9, 10.1.0.1")) == "203.0.113.9"


@pytest.mark.asyncio
async def test_redis_rate_limit_uses_expiring_hashed_account_and_ip_keys() -> None:
    class RedisProbe:
        arguments: tuple[object, ...] = ()

        async def eval(self, script: str, number_of_keys: int, *arguments: object) -> list[int]:
            self.arguments = arguments
            assert "EXPIRE" in script
            return [0, 0]

    redis = RedisProbe()
    limiter = RateLimiter()
    limiter.set_redis(redis)
    email = "student@example.com"
    account_key = _account_key("login", email)

    await limiter.check_many(
        [(account_key, 5), (("login", "ip", "203.0.113.9"), 30)],
        window_seconds=900,
    )

    key_arguments = redis.arguments[:2]
    assert key_arguments[0] == "skillpilot:ratelimit:login:account:" + account_key[-1]
    assert key_arguments[1] == "skillpilot:ratelimit:login:ip:203.0.113.9"
    assert email not in repr(key_arguments)
    assert redis.arguments[2:] == (900, 5, 30)


@pytest.mark.asyncio
async def test_redis_limit_returns_retry_after_from_expiring_key() -> None:
    class LimitedRedis:
        async def eval(self, script: str, number_of_keys: int, *arguments: object) -> list[int]:
            return [1, 13]

    limiter = RateLimiter()
    limiter.set_redis(LimitedRedis())

    with pytest.raises(ApiException) as error:
        await limiter.check_many([(("register", "ip", "203.0.113.9"), 20)], 3600)

    assert error.value.status_code == 429
    assert error.value.headers == {"Retry-After": "13"}