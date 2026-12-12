import json
import logging
from hashlib import sha256
from types import SimpleNamespace
from unittest.mock import AsyncMock, Mock

import pytest
from fastapi.testclient import TestClient

from app.core.audit import AuditEvent, record_audit
from app.core import events, rate_limit
from app.core.config import settings
from app.core.events import LOGIN_FAILED, REGISTER, bind_request_context, record_event, reset_request_context
from app.core.exceptions import ApiException
from app.core.logging import JsonFormatter, RequestLoggingMiddleware
from app.modules.identity import service
from app.modules.identity.schemas import LoginRequest


@pytest.mark.asyncio
async def test_record_event_persists_audit_fields_and_request_context(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    persisted: list[AuditEvent] = []

    async def insert(event: AuditEvent) -> AuditEvent:
        persisted.append(event)
        return event

    monkeypatch.setattr(
        AuditEvent,
        "get_settings",
        classmethod(lambda cls: SimpleNamespace(motor_collection=object())),
    )
    monkeypatch.setattr(AuditEvent, "insert", insert)
    context_token = bind_request_context(
        request_id="request-123",
        ip="127.0.0.1",
        user_agent="pytest-client",
    )
    try:
        await record_event(REGISTER, user_id="user-123", metadata={"source": "api"})
    finally:
        reset_request_context(context_token)

    assert len(persisted) == 1
    event = persisted[0]
    assert event.user_id == "user-123"
    assert event.event == REGISTER
    assert event.ip == "127.0.0.1"
    assert event.user_agent == "pytest-client"
    assert event.request_id == "request-123"
    assert event.metadata == {"source": "api"}
    assert AuditEvent.Settings.name == "audit_events"
    assert AuditEvent.Settings.indexes[0].document["expireAfterSeconds"] == 90 * 24 * 60 * 60


@pytest.mark.asyncio
async def test_record_audit_failure_warns_without_logging_exception_secrets(
    monkeypatch: pytest.MonkeyPatch,
    caplog: pytest.LogCaptureFixture,
) -> None:
    secret = "exception-secret-value"

    async def fail_insert(event: AuditEvent) -> None:
        raise RuntimeError(secret)

    monkeypatch.setattr(
        AuditEvent,
        "get_settings",
        classmethod(lambda cls: SimpleNamespace(motor_collection=object())),
    )
    monkeypatch.setattr(AuditEvent, "insert", fail_insert)
    with caplog.at_level(logging.WARNING, logger="app.core.audit"):
        await record_audit(
            event=LOGIN_FAILED,
            metadata={"email_sha256": sha256(b"user@example.com").hexdigest()},
        )

    assert "Audit event persistence failed" in caplog.text
    assert secret not in caplog.text
    assert "user@example.com" not in caplog.text


@pytest.mark.asyncio
async def test_failed_login_audit_stores_only_normalized_email_hash(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    events: list[tuple[str, dict[str, object] | None]] = []
    email = "Private.User@example.com"
    password = "login-password-secret"

    async def record(event: str, *, user_id: str | None = None, metadata: dict[str, object] | None = None) -> None:
        events.append((event, metadata))

    monkeypatch.setattr(service.repository, "get_user_by_email", AsyncMock(return_value=None))
    monkeypatch.setattr(service, "verify_password", Mock(return_value=False))
    monkeypatch.setattr(service, "record_event", record)

    with pytest.raises(ApiException):
        await service.login(LoginRequest(email=email, password=password))

    expected_hash = sha256(email.lower().encode("utf-8")).hexdigest()
    assert events == [(LOGIN_FAILED, {"email_sha256": expected_hash})]
    assert password not in repr(events)
    assert email not in repr(events)


def test_request_logging_returns_request_id_and_never_logs_credentials(
    client: TestClient,
    monkeypatch: pytest.MonkeyPatch,
    caplog: pytest.LogCaptureFixture,
) -> None:
    monkeypatch.setattr(
        "app.modules.identity.router.service.login",
        AsyncMock(side_effect=ApiException(status_code=401, code="INVALID_CREDENTIALS")),
    )
    password = "password-secret-value"
    bearer = "bearer-token-secret-value"
    email = "private-email-secret@example.com"

    with caplog.at_level(logging.INFO, logger="app"):
        response = client.post(
            "/api/v1/auth/login",
            headers={"X-Request-ID": "provided-request-id", "Authorization": f"Bearer {bearer}"},
            json={"email": email, "password": password},
        )
        generated_response = client.get("/health")

    assert response.status_code == 401
    assert response.headers["X-Request-ID"] == "provided-request-id"
    generated_request_id = generated_response.headers["X-Request-ID"]
    assert generated_request_id
    assert generated_request_id != "provided-request-id"

    request_records = [
        record
        for record in caplog.records
        if record.getMessage() == "HTTP request"
    ]
    login_log = next(record for record in request_records if record.request_id == "provided-request-id")
    assert login_log.method == "POST"
    assert login_log.path == "/api/v1/auth/login"
    assert login_log.status_code == 401
    assert login_log.duration_ms >= 0
    output = caplog.text
    assert password not in output
    assert bearer not in output
    assert email not in output


def test_json_formatter_emits_only_request_log_fields() -> None:
    record = logging.LogRecord(
        name="app",
        level=logging.INFO,
        pathname=__file__,
        lineno=1,
        msg="HTTP request",
        args=(),
        exc_info=None,
    )
    record.request_id = "request-123"
    record.method = "POST"
    record.path = "/api/v1/auth/login"
    record.status_code = 401
    record.duration_ms = 1.25
    record.password = "should-not-be-formatted"

    formatted = JsonFormatter().format(record)
    entry = json.loads(formatted)

    assert entry["request_id"] == "request-123"
    assert entry["status_code"] == 401
    assert "password" not in entry
    assert "should-not-be-formatted" not in formatted


@pytest.mark.asyncio
@pytest.mark.parametrize(
    ("peer_ip", "expected_ip"),
    [("10.1.0.2", "203.0.113.9"), ("198.51.100.10", "198.51.100.10")],
)
async def test_request_audit_ip_honours_trusted_proxies(
    monkeypatch: pytest.MonkeyPatch,
    peer_ip: str,
    expected_ip: str,
) -> None:
    monkeypatch.setattr(settings, "TRUSTED_PROXY_IPS", ["10.0.0.0/8"])
    rate_limit._trusted_proxy_networks.cache_clear()
    captured: dict[str, str | None] = {}

    async def app(scope: dict, receive: object, send: object) -> None:
        captured.update(events._request_context.get() or {})

    await RequestLoggingMiddleware(app)(
        {
            "type": "http",
            "method": "GET",
            "path": "/health",
            "headers": [(b"x-forwarded-for", b"203.0.113.9, 10.1.0.1")],
            "client": (peer_ip, 1234),
        },
        AsyncMock(),
        AsyncMock(),
    )

    rate_limit._trusted_proxy_networks.cache_clear()
    assert captured["ip"] == expected_ip
