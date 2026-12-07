from typing import Optional
from urllib.parse import urlsplit

from beanie import Document, init_beanie
from motor.motor_asyncio import AsyncIOMotorClient, AsyncIOMotorDatabase
import certifi

from app.core.config import settings
from app.core.audit import AuditEvent
from app.modules.identity.models import RefreshToken, User

MODELS: list[type[Document]] = [User, RefreshToken, AuditEvent]

client: Optional[AsyncIOMotorClient] = None
database: Optional[AsyncIOMotorDatabase] = None


async def init_db() -> None:
    global client, database

    uri = settings.MONGODB_URI
    parsed_uri = urlsplit(uri)
    client_options = {"tz_aware": True}
    hostname = parsed_uri.hostname
    if parsed_uri.scheme.lower() == "mongodb+srv" or (
        hostname is not None and hostname.lower().endswith(".mongodb.net")
    ):
        client_options["tlsCAFile"] = certifi.where()

    mongo_client = None
    try:
        mongo_client = AsyncIOMotorClient(uri, **client_options)
        await mongo_client.admin.command("ping")
    except Exception as exc:
        if mongo_client is not None:
            mongo_client.close()
        client = None
        database = None
        raise RuntimeError(
            f"MongoDB ping failed ({type(exc).__name__}); check the connection URI, "
            "Atlas IP allow-list, DNS, TLS, and credentials."
        ) from None

    client = mongo_client
    database = client[settings.DB_NAME]
    await init_beanie(database=database, document_models=MODELS)


async def close_db() -> None:
    global client, database

    if client is not None:
        client.close()
        client = None
        database = None