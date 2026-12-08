from contextlib import asynccontextmanager
from importlib import import_module
from typing import AsyncIterator

from fastapi import APIRouter, FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.core.config import settings
from app.core.database import close_db, init_db
from app.core.exceptions import register_exception_handlers
from app.core.logging import RequestLoggingMiddleware, configure_logging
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
        yield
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
    profile_router = import_module("app.modules.profile.router").router
    application.include_router(profile_router, prefix="/api/profile", tags=["Profile"])

    @application.get("/health", response_model=ApiResponse[dict[str, str]], tags=["Health"])
    async def health() -> ApiResponse[dict[str, str]]:
        return ApiResponse(data={"status": "ok"})


    return application

app = create_app()
