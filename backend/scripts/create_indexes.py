import asyncio
import json

from motor.motor_asyncio import AsyncIOMotorClient
from beanie import init_beanie

from app.core.config import settings
from app.core.database import MODELS, mongo_client_options


async def create_indexes() -> dict[str, object]:
    client = AsyncIOMotorClient(settings.MONGODB_URI, **mongo_client_options(settings.MONGODB_URI))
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