from contextvars import ContextVar, Token
from typing import Any

from app.core.audit import record_audit

REGISTER = "register"
LOGIN_SUCCESS = "login_success"
LOGIN_FAILED = "login_failed"
REFRESH = "refresh"
REFRESH_REUSE_DETECTED = "refresh_reuse_detected"
LOGOUT = "logout"
ACCOUNT_DELETED = "account_deleted"
RATE_LIMITED = "rate_limited"

_request_context: ContextVar[dict[str, str | None] | None] = ContextVar(
    "audit_request_context", default=None
)


def bind_request_context(
    *, request_id: str, ip: str | None, user_agent: str | None
) -> Token[dict[str, str | None] | None]:
    return _request_context.set({"request_id": request_id, "ip": ip, "user_agent": user_agent})


def reset_request_context(token: Token[dict[str, str | None] | None]) -> None:
    _request_context.reset(token)


async def record_event(
    event: str,
    *,
    user_id: str | None = None,
    metadata: dict[str, Any] | None = None,
) -> None:
    context = _request_context.get() or {}
    await record_audit(
        event=event,
        user_id=user_id,
        ip=context.get("ip"),
        user_agent=context.get("user_agent"),
        request_id=context.get("request_id"),
        metadata=metadata,
    )