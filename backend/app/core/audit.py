import logging
from typing import Any

from pydantic import Field
from pymongo import ASCENDING, IndexModel

from app.core.base_document import BaseDocument

logger = logging.getLogger("app.core.audit")


class AuditEvent(BaseDocument):
    user_id: str | None = None
    event: str
    ip: str | None = None
    user_agent: str | None = None
    request_id: str | None = None
    metadata: dict[str, Any] = Field(default_factory=dict)

    class Settings:
        name = "audit_events"
        indexes = [IndexModel([("created_at", ASCENDING)], expireAfterSeconds=90 * 24 * 60 * 60)]


async def record_audit(
    *,
    event: str,
    user_id: str | None = None,
    ip: str | None = None,
    user_agent: str | None = None,
    request_id: str | None = None,
    metadata: dict[str, Any] | None = None,
) -> None:
    try:
        await AuditEvent(
            user_id=user_id,
            event=event,
            ip=ip,
            user_agent=user_agent,
            request_id=request_id,
            metadata=metadata or {},
        ).insert()
    except Exception as exc:
        logger.warning(
            "Audit event persistence failed",
            extra={"event": event, "error_type": type(exc).__name__},
        )