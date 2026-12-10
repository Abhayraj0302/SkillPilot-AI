import asyncio
import json
from urllib.parse import urlsplit

import certifi
from motor.motor_asyncio import AsyncIOMotorClient
from beanie import init_beanie

from app.core.config import settings
from app.core.database import MODELS


async def create_indexes() -> dict[str, object]:
    parsed_uri = urlsplit(settings.MONGODB_URI)
    options: dict[str, object] = {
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
        options["tlsCAFile"] = certifi.where()

    client = AsyncIOMotorClient(settings.MONGODB_URI, **options)
    try:
        await client.admin.command("ping")
        await init_beanie(
            database=client[settings.DB_NAME],
            document_models=MODELS,
            skip_indexes=False,
        )
        return {"database": settings.DB_NAME, "models_indexed": len(MODELS)}
    finally:
        client.close()


def main() -> None:
    print(json.dumps(asyncio.run(create_indexes()), sort_keys=True))


if __name__ == "__main__":
    main()