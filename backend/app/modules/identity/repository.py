from datetime import datetime

from beanie import PydanticObjectId
from bson.errors import InvalidId
from pymongo import ReturnDocument
from pymongo.errors import DuplicateKeyError

from app.core import database
from app.core.base_document import utc_now
from app.modules.identity.models import RefreshToken, User
from app.modules.profile.models import Profile


async def get_user_by_email(email: str) -> User | None:
    return await User.find_one(User.email == email)


async def get_user_by_id(user_id: str) -> User | None:
    try:
        object_id = PydanticObjectId(user_id)
    except (InvalidId, TypeError, ValueError):
        return None
    return await User.get(object_id)


async def create_user_with_profile(
    user: User,
    profile: Profile,
    refresh_token: RefreshToken | None = None,
) -> User:
    if database.client is None:
        raise RuntimeError("MongoDB client is not initialized")

    async with await database.client.start_session() as session:
        async with session.start_transaction():
            await user.insert(session=session)
            await profile.insert(session=session)
            if refresh_token is not None:
                await refresh_token.insert(session=session)
    return user


async def get_profile_by_user_id(user_id: PydanticObjectId) -> Profile | None:
    return await Profile.get(user_id)


async def create_profile_if_missing(profile: Profile) -> Profile:
    try:
        return await profile.insert()
    except DuplicateKeyError:
        existing_profile = await Profile.get(profile.id)
        if existing_profile is None:
            raise
        return existing_profile


async def update_last_login(user_id: PydanticObjectId, last_login_at: datetime) -> None:
    await User.get_motor_collection().update_one(
        {"_id": user_id},
        {"$set": {"last_login_at": last_login_at}},
    )


async def update_profile(
    user_id: PydanticObjectId,
    set_values: dict[str, object],
    skills_add: list[str],
    skills_remove: list[str],
) -> Profile | None:
    kept_skills = {
        "$filter": {
            "input": {"$ifNull": ["$skills", []]},
            "as": "skill",
            "cond": {"$not": [{"$in": ["$$skill", {"$literal": skills_remove}]}]},
        }
    }
    # $setUnion does not preserve order, so append unseen additions after the kept skills instead.
    skills_expression = {
        "$concatArrays": [
            kept_skills,
            {
                "$filter": {
                    "input": {"$literal": list(dict.fromkeys(skills_add))},
                    "as": "skill",
                    "cond": {"$not": [{"$in": ["$$skill", kept_skills]}]},
                }
            },
        ]
    }
    update_values: dict[str, object] = {
        field: {"$literal": value}
        for field, value in set_values.items()
    }
    update_values["updated_at"] = {"$literal": utc_now()}
    if skills_add or skills_remove:
        update_values["skills"] = skills_expression

    query: dict[str, object] = {"_id": user_id}
    if skills_add or skills_remove:
        query["$expr"] = {"$lte": [{"$size": skills_expression}, 50]}

    result = await Profile.get_motor_collection().find_one_and_update(
        query,
        [{"$set": update_values}],
        return_document=ReturnDocument.AFTER,
    )
    return Profile.model_validate(result) if result is not None else None


async def save_refresh_token(token: RefreshToken) -> RefreshToken:
    return await token.insert()


async def get_refresh_token(jti: str) -> RefreshToken | None:
    return await RefreshToken.find_one(RefreshToken.jti == jti)


async def revoke_refresh_token(token: RefreshToken, *, rotated: bool = False) -> bool:
    revoked_at = utc_now()
    result = await RefreshToken.get_motor_collection().update_one(
        {"_id": token.id, "revoked": False},
        {
            "$set": {
                "revoked": True,
                "revoked_at": revoked_at,
                "rotated_at": revoked_at if rotated else None,
                "updated_at": revoked_at,
            }
        },
    )
    return result.matched_count == 1


async def revoke_all_for_user(user_id: str) -> None:
    revoked_at = utc_now()
    try:
        object_id = PydanticObjectId(user_id)
    except (InvalidId, TypeError, ValueError):
        object_id = None
    if object_id is not None:
        # Bumping the version invalidates access tokens issued before this revocation.
        await User.get_motor_collection().update_one(
            {"_id": object_id},
            {"$inc": {"token_version": 1}, "$set": {"updated_at": revoked_at}},
        )
    await RefreshToken.get_motor_collection().update_many(
        {"user_id": user_id},
        {
            "$set": {
                "revoked": True,
                "revoked_at": revoked_at,
                "rotated_at": None,
                "updated_at": revoked_at,
            }
        },
    )


async def delete_account(user_id: str) -> bool:
    try:
        object_id = PydanticObjectId(user_id)
    except (InvalidId, TypeError, ValueError):
        return False

    if database.client is None:
        raise RuntimeError("MongoDB client is not initialized")

    async with await database.client.start_session() as session:
        async with session.start_transaction():
            result = await User.get_motor_collection().delete_one(
                {"_id": object_id},
                session=session,
            )
            await Profile.get_motor_collection().delete_one(
                {"_id": object_id},
                session=session,
            )
            await RefreshToken.get_motor_collection().delete_many(
                {"user_id": user_id},
                session=session,
            )
    return result.deleted_count == 1