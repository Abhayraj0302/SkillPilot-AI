from datetime import datetime, timezone
from unittest.mock import AsyncMock

import pytest
from fastapi.testclient import TestClient
from pydantic import ValidationError

from app.core.config import Settings, settings
from app.core.exceptions import ApiException
from app.core.logging import RequestMetrics
from app.core.rate_limit import SlidingWindowLimiter
from app.core.responses import ApiResponse, PageResponse
from app.core.security import (
    create_access_token,
    create_refresh_token,
    decode_token,
    hash_password,
    verify_password,
)

def test_password_hash_and_verification() -> None:
    password = "a-long-test-password"
    password_hash = hash_password(password)

    assert password_hash != password
    assert verify_password(password, password_hash)
    assert not verify_password("wrong-password", password_hash)
    assert not verify_password(password, "invalid-hash")


def test_hash_password_rejects_more_than_72_utf8_bytes() -> None:
    with pytest.raises(ApiException) as error:
        hash_password("A1" + "😀" * 20)

    assert error.value.status_code == 422
    assert error.value.code == "VALIDATION_ERROR"
    assert error.value.details[0]["location"] == ["body", "password"]
    assert "72 UTF-8 bytes" in error.value.details[0]["message"]


def test_verify_password_still_checks_bcrypt_for_overlong_password() -> None:
    password_hash = hash_password("StudentPass123")

    assert not verify_password("StudentPass123" + "x" * 60, password_hash)


def test_settings_validate_secret_environment_and_cors() -> None:
    base = {"MONGODB_URI": "mongodb://localhost:27017", "JWT_SECRET": "s" * 32}

    with pytest.raises(ValidationError, match="at least 32 characters"):
        Settings(MONGODB_URI=base["MONGODB_URI"], JWT_SECRET="short")
    with pytest.raises(ValidationError):
        Settings(**base, ENV="invalid")
    with pytest.raises(ValidationError, match="CORS_ORIGINS"):
        Settings(**base, ENV="prod")
    with pytest.raises(ValidationError, match="must not contain"):
        Settings(**base, ENV="prod", CORS_ORIGINS=["*"])
    with pytest.raises(ValidationError, match="REDIS_URL"):
        Settings(**base, ENV="prod", CORS_ORIGINS=["https://client.example"])
    with pytest.raises(ValidationError):
        Settings(**base, JWT_ALGORITHM="none")
    with pytest.raises(ValidationError):
        Settings(**base, ACCESS_TOKEN_MINUTES=0)
    with pytest.raises(ValidationError, match="MONGO_MIN_POOL_SIZE"):
        Settings(**base, MONGO_MIN_POOL_SIZE=10, MONGO_MAX_POOL_SIZE=5)

    production = Settings(
        **base,
        ENV="prod",
        CORS_ORIGINS=["https://client.example"],
        REDIS_URL="redis://localhost:6379/0",
    )
    assert production.ENV == "prod"
    assert production.LOGIN_RATE_LIMIT == 5
    assert production.LOGIN_RATE_WINDOW_SECONDS == 900
    assert production.REGISTER_RATE_LIMIT == 20
    assert production.REGISTER_RATE_WINDOW_SECONDS == 3600
    assert production.REFRESH_RATE_LIMIT == 30
    assert production.REFRESH_RATE_WINDOW_SECONDS == 60
    assert production.MONGO_MAX_POOL_SIZE == 100


def test_sliding_window_limiter_expires_attempts(monkeypatch: pytest.MonkeyPatch) -> None:
    from app.core import rate_limit

    now = [10.0]
    monkeypatch.setattr(rate_limit.time, "monotonic", lambda: now[0])
    limiter = SlidingWindowLimiter()
    key = ("login", "127.0.0.1", "user@example.com")
    limiter.check(key, limit=2, window_seconds=15)
    now[0] = 11.0
    limiter.check(key, limit=2, window_seconds=15)

    now[0] = 24.0
    with pytest.raises(ApiException) as error:
        limiter.check(key, limit=2, window_seconds=15)
    assert error.value.status_code == 429

    now[0] = 25.0
    limiter.check(key, limit=2, window_seconds=15)


def test_access_and_refresh_tokens_have_distinct_types() -> None:
    access_token, expires_in = create_access_token("user-123", "student")
    refresh_token, refresh_jti, expires_at = create_refresh_token("user-123")

    assert decode_token(access_token, "access")["type"] == "access"
    assert decode_token(refresh_token, "refresh")["type"] == "refresh"
    assert expires_in > 0
    assert refresh_jti
    assert expires_at.tzinfo is not None
    assert expires_at > datetime.now(timezone.utc)
    with pytest.raises(ApiException) as error:
        decode_token(access_token, "refresh")
    assert error.value.status_code == 401
    assert error.value.code == "INVALID_TOKEN"


def test_response_models() -> None:
    response = ApiResponse[str](data="ready")
    page = PageResponse[int](items=[1, 2], page=1, page_size=2, total=5)

    assert response.model_dump()["data"] == "ready"
    assert page.total_pages == 3


def test_request_metrics_expose_only_aggregates_and_latency_percentiles() -> None:
    metrics = RequestMetrics()
    metrics.record(status_code=200, duration_seconds=0.01)
    metrics.record(status_code=422, duration_seconds=0.02)
    metrics.record(status_code=500, duration_seconds=0.03)

    snapshot = metrics.snapshot()

    assert snapshot["requests"] == 3
    assert snapshot["errors"] == 2
    assert snapshot["p95_latency_ms"] == 30
    assert snapshot["p99_latency_ms"] == 30
    assert not {"path", "email", "user_id", "ip", "user_agent"}.intersection(snapshot)


def test_health_and_openapi_endpoints(client: TestClient) -> None:
    health_response = client.get("/health")
    docs_response = client.get("/docs")

    assert health_response.status_code == 200
    assert health_response.json()["data"]["status"] == "ok"
    assert docs_response.status_code == 200


def test_readiness_checks_database_and_rate_limiter(client: TestClient, monkeypatch: pytest.MonkeyPatch) -> None:
    database_ping = AsyncMock()
    limiter_ping = AsyncMock()
    monkeypatch.setattr("app.main.ping_database", database_ping)
    monkeypatch.setattr("app.main.ping_rate_limiter", limiter_ping)

    response = client.get("/health/ready")

    assert response.status_code == 200
    assert response.json()["data"] == {"status": "ready", "database": "ok", "rate_limiter": "ok"}
    database_ping.assert_awaited_once()
    limiter_ping.assert_awaited_once()


def test_readiness_returns_service_unavailable_when_database_is_down(
    client: TestClient,
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    monkeypatch.setattr("app.main.ping_database", AsyncMock(side_effect=RuntimeError("private detail")))
    monkeypatch.setattr("app.main.ping_rate_limiter", AsyncMock())

    response = client.get("/health/ready")

    assert response.status_code == 503
    assert response.json()["error"]["code"] == "SERVICE_NOT_READY"
    assert "private detail" not in response.text


def test_metrics_endpoint_returns_low_cardinality_aggregates(client: TestClient) -> None:
    response = client.get("/metrics")

    assert response.status_code == 200
    assert {"requests", "errors", "requests_per_second", "p95_latency_ms", "p99_latency_ms"} <= response.json().keys()
    assert not {"path", "email", "user_id", "ip", "user_agent"}.intersection(response.json())


def test_production_app_disables_docs_and_openapi(monkeypatch: pytest.MonkeyPatch) -> None:
    from app.main import create_app

    monkeypatch.setattr(settings, "ENV", "prod")
    monkeypatch.setattr(settings, "CORS_ORIGINS", ["https://client.example"])
    production_client = TestClient(create_app())
    docs = production_client.get("/docs")
    openapi = production_client.get("/openapi.json")

    assert docs.status_code == 404
    assert openapi.status_code == 404