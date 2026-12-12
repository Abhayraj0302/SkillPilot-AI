import argparse
import asyncio
import json
from collections.abc import AsyncIterator
from typing import Any

from motor.motor_asyncio import AsyncIOMotorClient
from pydantic import TypeAdapter, ValidationError
from pymongo import UpdateOne

from app.core.base_document import utc_now
from app.core.config import settings
from app.core.database import mongo_client_options
from app.modules.profile.models import ProfileSkill
from app.modules.profile.schemas import ProfileSet


PROFILE_METADATA_FIELDS = {
    "bio": "bio",
    "phone": "phone",
    "linkedin_url": "linkedin_url",
    "github_url": "github_url",
    "portfolio_url": "portfolio_url",
    "college": "college",
    "branch": "branch",
    "year_of_study": "year_of_study",
    "degree": "degree",
    "graduation_year": "graduation_year",
    "cgpa": "cgpa",
    "target_role": "target_role",
}
CONTRACT_FIELDS = ("metadata", "full_name", "profile_version", "profile_update_operations")


def profile_document_from_user(user: dict[str, Any]) -> dict[str, Any]:
    metadata = user.get("metadata")
    if metadata is None:
        metadata = {}
    if not isinstance(metadata, dict):
        raise ValueError(f"User {user['_id']} has invalid profile metadata")
    skills = metadata.get("skills", [])
    if skills is None:
        skills = []
    if not isinstance(skills, list):
        raise ValueError(f"User {user['_id']} has invalid profile skills")
    if len(skills) > 50:
        raise ValueError(f"User {user['_id']} has profile data outside the new profile constraints")

    profile_values = {
        "full_name": user.get("full_name") or "",
        **{
            profile_field: metadata.get(metadata_field)
            for metadata_field, profile_field in PROFILE_METADATA_FIELDS.items()
        },
    }
    try:
        validated_values = ProfileSet.model_validate(profile_values).model_dump()
        validated_skills = TypeAdapter(list[ProfileSkill]).validate_python(skills)
    except ValidationError as error:
        raise ValueError(f"User {user['_id']} has profile data outside the new profile constraints") from error
    return {
        "_id": user["_id"],
        **validated_values,
        "skills": validated_skills,
        "updated_at": user.get("updated_at") or utc_now(),
    }


async def _batches(cursor: Any, batch_size: int) -> AsyncIterator[list[dict[str, Any]]]:
    batch: list[dict[str, Any]] = []
    async for document in cursor:
        batch.append(document)
        if len(batch) == batch_size:
            yield batch
            batch = []
    if batch:
        yield batch


async def migrate_profiles(
    database: Any,
    *,
    batch_size: int = 500,
    dry_run: bool = False,
    contract: bool = False,
) -> dict[str, int | bool]:
    if batch_size < 1:
        raise ValueError("batch_size must be greater than zero")

    users = database["users"]
    profiles = database["profiles"]
    source_count = await users.count_documents({})
    processed_count = 0
    verified_count = 0
    existing_count = 0
    projection = {"_id": 1, "full_name": 1, "metadata": 1, "updated_at": 1}

    async for batch in _batches(users.find({}, projection=projection).batch_size(batch_size), batch_size):
        profile_ids = [user["_id"] for user in batch]
        existing_profiles = await profiles.find(
            {"_id": {"$in": profile_ids}},
            projection={"_id": 1},
        ).to_list(length=len(batch))
        existing_ids = {profile["_id"] for profile in existing_profiles}
        profile_documents = [
            profile_document_from_user(user)
            for user in batch
            if user["_id"] not in existing_ids
        ]
        processed_count += len(batch)
        existing_count += len(existing_ids)

        if not dry_run:
            if profile_documents:
                await profiles.bulk_write(
                    [
                        UpdateOne(
                            {"_id": profile["_id"]},
                            {"$setOnInsert": profile},
                            upsert=True,
                        )
                        for profile in profile_documents
                    ],
                    ordered=False,
                )
            verified_count += await profiles.count_documents({"_id": {"$in": profile_ids}})

    if not dry_run and (processed_count != source_count or verified_count != source_count):
        raise RuntimeError(
            f"Profile migration count verification failed: users={source_count}, "
            f"processed={processed_count}, profiles={verified_count}"
        )

    cleaned_count = 0
    if contract and not dry_run:
        async for batch in _batches(users.find({}, projection={"_id": 1}).batch_size(batch_size), batch_size):
            await users.bulk_write(
                [
                    UpdateOne(
                        {"_id": user["_id"]},
                        {"$unset": {field: "" for field in CONTRACT_FIELDS}},
                    )
                    for user in batch
                ],
                ordered=False,
            )
            cleaned_count += len(batch)

    return {
        "source_users": source_count,
        "processed_users": processed_count,
        "existing_profiles": existing_count,
        "verified_profiles": verified_count,
        "contract_cleanup_users": cleaned_count,
        "dry_run": dry_run,
        "contract": contract,
    }


async def _run(args: argparse.Namespace) -> None:
    client = AsyncIOMotorClient(settings.MONGODB_URI, **mongo_client_options(settings.MONGODB_URI))
    try:
        result = await migrate_profiles(
            client[settings.DB_NAME],
            batch_size=args.batch_size,
            dry_run=args.dry_run,
            contract=args.contract,
        )
        print(json.dumps(result, sort_keys=True))
    finally:
        client.close()


def main() -> None:
    parser = argparse.ArgumentParser(description="Migrate embedded user profile data into profiles documents.")
    parser.add_argument("--batch-size", type=int, default=500)
    parser.add_argument("--dry-run", action="store_true", help="Validate and report without writing changes.")
    parser.add_argument(
        "--contract",
        action="store_true",
        help="After verified profile migration, remove legacy profile fields from user documents.",
    )
    args = parser.parse_args()
    asyncio.run(_run(args))


if __name__ == "__main__":
    main()