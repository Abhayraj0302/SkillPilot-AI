from contextlib import asynccontextmanager
from importlib import import_module
from typing import AsyncIterator

from fastapi import APIRouter, FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.core.config import settings
from app.core.database import close_db, init_db, ping_database
from app.core.exceptions import ApiException, register_exception_handlers
from app.core.logging import RequestLoggingMiddleware, configure_logging, request_metrics
from app.core.rate_limit import close_rate_limiter, init_rate_limiter, ping_rate_limiter
from app.core.responses import ApiResponse

MODULE_NAMES = (
    "identity",
    "student",
    "skill",
    "assessment",
    "career",
    "roadmap",
    "learning",
    "opportunity",
    "portfolio",
    "notification",
    "document",
    "privacy",
    "organization",
    "profile",
)


@asynccontextmanager
async def lifespan(app: FastAPI) -> AsyncIterator[None]:
    await init_db()
    try:
        await init_rate_limiter()
        yield
    finally:
        try:
            await close_rate_limiter()
        finally:
            await close_db()


def create_app() -> FastAPI:
    configure_logging()
    production = settings.ENV == "prod"
    application = FastAPI(
        title="Skillpilot API",
        version="1.0.0",
        lifespan=lifespan,
        docs_url=None if production else "/docs",
        redoc_url=None if production else "/redoc",
        openapi_url=None if production else "/openapi.json",
    )
    application.add_middleware(
        CORSMiddleware,
        allow_origins=settings.CORS_ORIGINS,
        allow_credentials=False,
        allow_methods=["*"],
        allow_headers=["*"],
    )
    application.add_middleware(RequestLoggingMiddleware)
    register_exception_handlers(application)

    api_v1_router = APIRouter()
    for module_name in MODULE_NAMES:
        module_router = import_module(f"app.modules.{module_name}.router").router
        prefix = "/auth" if module_name == "identity" else f"/{module_name}"
        tag = "Auth" if module_name == "identity" else module_name.title()
        api_v1_router.include_router(module_router, prefix=prefix, tags=[tag])
    application.include_router(api_v1_router, prefix="/api/v1")

    @application.get("/health", response_model=ApiResponse[dict[str, str]], tags=["Health"])
    async def health() -> ApiResponse[dict[str, str]]:
        return ApiResponse(data={"status": "ok"})

    @application.get(
        "/health/ready",
        response_model=ApiResponse[dict[str, str]],
        responses={503: {"description": "A required service is not ready"}},
        tags=["Health"],
    )
    async def readiness() -> ApiResponse[dict[str, str]]:
        try:
            await ping_database()
            await ping_rate_limiter()
        except Exception:
            raise ApiException(
                status_code=503,
                code="SERVICE_NOT_READY",
                message="A required service is not ready",
            ) from None
        return ApiResponse(data={"status": "ready", "database": "ok", "rate_limiter": "ok"})

    @application.get("/metrics", tags=["Monitoring"])
    async def metrics() -> dict[str, int | float]:
        return request_metrics.snapshot()

    return application

app = create_app()
