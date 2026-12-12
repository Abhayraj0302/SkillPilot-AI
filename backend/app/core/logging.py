import json
import logging
import re
import time
from collections import deque
from datetime import datetime, timezone
from math import ceil
from threading import Lock
from typing import Any
from uuid import uuid4

from app.core.events import bind_request_context, reset_request_context
from app.core.rate_limit import resolve_client_ip

_REQUEST_ID_PATTERN = re.compile(r"^[A-Za-z0-9._-]{1,128}$")
_LOG_FIELDS = ("request_id", "method", "path", "status_code", "duration_ms")
logger = logging.getLogger("app")


class RequestMetrics:
    def __init__(self, max_samples: int = 10_000) -> None:
        self._samples: deque[tuple[float, int, float]] = deque(maxlen=max_samples)
        self._lock = Lock()

    def record(self, status_code: int, duration_seconds: float) -> None:
        with self._lock:
            self._samples.append((time.monotonic(), status_code, duration_seconds * 1000))

    def snapshot(self, window_seconds: int = 60) -> dict[str, int | float]:
        cutoff = time.monotonic() - window_seconds
        with self._lock:
            while self._samples and self._samples[0][0] < cutoff:
                self._samples.popleft()
            samples = list(self._samples)

        durations = sorted(sample[2] for sample in samples)

        def percentile(value: float) -> float:
            if not durations:
                return 0.0
            index = max(0, ceil(value * len(durations)) - 1)
            return round(durations[index], 2)

        return {
            "window_seconds": window_seconds,
            "requests": len(samples),
            "errors": sum(status_code >= 400 for _, status_code, _ in samples),
            "requests_per_second": round(len(samples) / window_seconds, 3),
            "p95_latency_ms": percentile(0.95),
            "p99_latency_ms": percentile(0.99),
        }


request_metrics = RequestMetrics()


class JsonFormatter(logging.Formatter):
    def format(self, record: logging.LogRecord) -> str:
        entry: dict[str, Any] = {
            "timestamp": datetime.fromtimestamp(record.created, timezone.utc).isoformat(),
            "level": record.levelname,
            "logger": record.name,
            "message": record.getMessage(),
        }
        for field in _LOG_FIELDS:
            if hasattr(record, field):
                entry[field] = getattr(record, field)
        return json.dumps(entry, separators=(",", ":"), ensure_ascii=False)


def configure_logging() -> None:
    logging.basicConfig(level=logging.INFO)
    root_logger = logging.getLogger()
    for handler in root_logger.handlers:
        handler.setFormatter(JsonFormatter())
    root_logger.setLevel(logging.INFO)


class RequestLoggingMiddleware:
    def __init__(self, app: Any) -> None:
        self.app = app

    async def __call__(self, scope: dict[str, Any], receive: Any, send: Any) -> None:
        if scope["type"] != "http":
            await self.app(scope, receive, send)
            return

        headers = {key.lower(): value for key, value in scope.get("headers", [])}
        supplied_request_id = headers.get(b"x-request-id", b"").decode("latin-1").strip()
        request_id = (
            supplied_request_id
            if _REQUEST_ID_PATTERN.fullmatch(supplied_request_id)
            else str(uuid4())
        )
        client = scope.get("client")
        forwarded_for = headers.get(b"x-forwarded-for", b"").decode("latin-1")
        ip = resolve_client_ip(client[0], forwarded_for) if client else None
        user_agent = headers.get(b"user-agent", b"").decode("latin-1") or None
        scope.setdefault("state", {})["request_id"] = request_id
        context_token = bind_request_context(request_id=request_id, ip=ip, user_agent=user_agent)
        started_at = time.perf_counter()
        metrics_path = scope.get("path") == "/metrics"
        status_code = 500

        async def send_with_request_id(message: dict[str, Any]) -> None:
            nonlocal status_code
            if message["type"] == "http.response.start":
                status_code = message["status"]
                response_headers = [
                    (key, value)
                    for key, value in message.get("headers", [])
                    if key.lower() != b"x-request-id"
                ]
                response_headers.append((b"x-request-id", request_id.encode("ascii")))
                message = {**message, "headers": response_headers}
            await send(message)

        try:
            await self.app(scope, receive, send_with_request_id)
        except Exception:
            status_code = 500
            raise
        finally:
            duration_seconds = time.perf_counter() - started_at
            logger.info(
                "HTTP request",
                extra={
                    "request_id": request_id,
                    "method": scope.get("method", ""),
                    "path": scope.get("path", ""),
                    "status_code": status_code,
                    "duration_ms": round(duration_seconds * 1000, 2),
                },
            )
            if not metrics_path:
                request_metrics.record(status_code, duration_seconds)
            reset_request_context(context_token)