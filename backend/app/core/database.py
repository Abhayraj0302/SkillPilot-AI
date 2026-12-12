from typing import Optional
from urllib.parse import urlsplit

from beanie import Document, init_beanie
from motor.motor_asyncio import AsyncIOMotorClient, AsyncIOMotorDatabase
import certifi

from app.core.config import settings
from app.core.audit import AuditEvent
from app.modules.identity.models import RefreshToken, User
from app.modules.profile.models import Profile

MODELS: list[type[Document]] = [User, Profile, RefreshToken, AuditEvent]

client: Optional[AsyncIOMotorClient] = None
database: Optional[AsyncIOMotorDatabase] = None


def mongo_client_options(uri: str) -> dict[str, object]:
    parsed_uri = urlsplit(uri)
    client_options: dict[str, object] = {
        "tz_aware": True,
        "minPoolSize": settings.MONGO_MIN_POOL_SIZE,
        "maxPoolSize": settings.MONGO_MAX_POOL_SIZE,
        "maxIdleTimeMS": settings.MONGO_MAX_IDLE_TIME_MS,
        "serverSelectionTimeoutMS": settings.MONGO_SERVER_SELECTION_TIMEOUT_MS,
        "connectTimeoutMS": settings.MONGO_CONNECT_TIMEOUT_MS,
        "socketTimeoutMS": settings.MONGO_SOCKET_TIMEOUT_MS,
        "waitQueueTimeoutMS": settings.MONGO_WAIT_QUEUE_TIMEOUT_MS,
    }
    hostname = parsed_uri.hostname
    if parsed_uri.scheme.lower() == "mongodb+srv" or (
        hostname is not None and hostname.lower().endswith(".mongodb.net")
    ):
        client_options["tlsCAFile"] = certifi.where()
    return client_options


def _supports_transactions(hello: dict[str, object]) -> bool:
    return bool(hello.get("setName")) or hello.get("msg") == "isdbgrid"


async def init_db() -> None:
    global client, database

    uri = settings.MONGODB_URI
    mongo_client = None
    try:
        mongo_client = AsyncIOMotorClient(uri, **mongo_client_options(uri))
        hello = await mongo_client.admin.command("hello")
    except Exception as exc:
        if mongo_client is not None:
            mongo_client.close()
        client = None
        database = None
        raise RuntimeError(
            f"MongoDB ping failed ({type(exc).__name__}); check the connection URI, "
            "Atlas IP allow-list, DNS, TLS, and credentials."
        ) from None

    if not _supports_transactions(hello):
        mongo_client.close()
        raise RuntimeError(
            "MongoDB must be a replica set or sharded cluster because registration and account "
            "deletion use transactions; run a local server as a single-node replica set."
        )

    client = mongo_client
    database = client[settings.DB_NAME]
    await init_beanie(
        database=database,
        document_models=MODELS,
        skip_indexes=settings.ENV == "prod",
    )


async def ping_database() -> None:
    if client is None:
        raise RuntimeError("MongoDB client is not initialized")
    await client.admin.command("ping")


async def close_db() -> None:
    global client, database

    if client is not None:
        client.close()
        client = None
        database = None