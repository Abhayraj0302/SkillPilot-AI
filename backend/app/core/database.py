from typing import Optional

from beanie import Document, init_beanie
from motor.motor_asyncio import AsyncIOMotorClient, AsyncIOMotorDatabase

from app.core.config import settings

MODELS: list[type[Document]] = []

client: Optional[AsyncIOMotorClient] = None
database: Optional[AsyncIOMotorDatabase] = None


async def init_db() -> None:
    global client, database

    client = AsyncIOMotorClient(settings.MONGODB_URI)
    database = client[settings.DB_NAME]
    await init_beanie(database=database, document_models=MODELS)


async def close_db() -> None:
    global client, database

    if client is not None:
        client.close()
        client = None
        database = None