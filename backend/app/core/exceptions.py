from typing import Any, Mapping, Optional
from fastapi import FastAPI, Request
from fastapi.encoders import jsonable_encoder
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from starlette.exceptions import HTTPException as StarletteHTTPException


class ApiException(Exception):
    def __init__(
        self,
        status_code: int = 400,
        code: str = "API_ERROR",
        message: str = "An error occurred",
        details: Any = None,
        headers: Optional[Mapping[str, str]] = None,
    ) -> None:
        super().__init__(message)
        self.status_code = status_code
        self.code = code
        self.message = message
        self.details = details
        self.headers = dict(headers) if headers else None


def _error_response(
    status_code: int,
    code: str,
    message: str,
    details: Any = None,
    headers: Optional[Mapping[str, str]] = None,
) -> JSONResponse:
    response_headers = dict(headers) if headers else {}
    if status_code == 429 and not any(key.lower() == "retry-after" for key in response_headers):
        response_headers["Retry-After"] = "60"
    error: dict[str, Any] = {
        "code": "RATE_LIMITED" if status_code == 429 else code,
        "message": message,
        "details": jsonable_encoder(details) if details is not None else None,
    }
    return JSONResponse(
        status_code=status_code,
        content={"success": False, "error": error},
        headers=response_headers or None,
    )


async def api_exception_handler(request: Request, exc: ApiException) -> JSONResponse:
    return _error_response(exc.status_code, exc.code, exc.message, exc.details, exc.headers)


async def http_exception_handler(request: Request, exc: StarletteHTTPException) -> JSONResponse:
    detail = exc.detail
    if isinstance(detail, dict):
        code = str(detail.get("code", f"HTTP_{exc.status_code}"))
        message = str(detail.get("message", "Request failed"))
        details = detail.get("details")
    else:
        code = "RATE_LIMITED" if exc.status_code == 429 else f"HTTP_{exc.status_code}"
        message = str(detail)
        details = None
    return _error_response(exc.status_code, code, message, details, exc.headers)


async def validation_exception_handler(request: Request, exc: RequestValidationError) -> JSONResponse:
    errors = [
        {"location": error["loc"], "message": error["msg"], "type": error["type"]}
        for error in exc.errors()
    ]
    return _error_response(422, "VALIDATION_ERROR", "Request validation failed", errors)


async def unhandled_exception_handler(request: Request, exc: Exception) -> JSONResponse:
    request_id = request.scope.get("state", {}).get("request_id")
    headers = {"X-Request-ID": request_id} if request_id else None
    return _error_response(
        500,
        "INTERNAL_SERVER_ERROR",
        "An unexpected error occurred",
        headers=headers,
    )


def register_exception_handlers(app: FastAPI) -> None:
    app.add_exception_handler(ApiException, api_exception_handler)
    app.add_exception_handler(StarletteHTTPException, http_exception_handler)
    app.add_exception_handler(RequestValidationError, validation_exception_handler)
    app.add_exception_handler(Exception, unhandled_exception_handler)