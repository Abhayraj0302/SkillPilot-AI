from contextlib import asynccontextmanager
from importlib import import_module
from typing import AsyncIterator

from fastapi import APIRouter, FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.core.database import close_db, init_db
from app.core.exceptions import register_exception_handlers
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
)


@asynccontextmanager
async def lifespan(app: FastAPI) -> AsyncIterator[None]:
    await init_db()
    try:
        yield
    finally:
        await close_db()


app = FastAPI(title="Skillpilot API", version="1.0.0", lifespan=lifespan)
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)
register_exception_handlers(app)

api_v1_router = APIRouter()
for module_name in MODULE_NAMES:
    module_router = import_module(f"app.modules.{module_name}.router").router
    api_v1_router.include_router(module_router, prefix=f"/{module_name}", tags=[module_name.title()])
app.include_router(api_v1_router, prefix="/api/v1")


@app.get("/health", response_model=ApiResponse[dict[str, str]], tags=["Health"])
async def health() -> ApiResponse[dict[str, str]]:
    return ApiResponse(data={"status": "ok"})