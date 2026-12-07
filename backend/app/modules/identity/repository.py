from beanie import PydanticObjectId

from app.core.base_document import utc_now
from app.modules.identity.models import RefreshToken, User


async def get_user_by_email(email: str) -> User | None:
    return await User.find_one(User.email == email)


async def get_user_by_id(user_id: str) -> User | None:
    try:
        object_id = PydanticObjectId(user_id)
    except (TypeError, ValueError):
        return None
    return await User.get(object_id)


async def create_user(user: User) -> User:
    return await user.insert()


async def save_user(user: User) -> User:
    return await user.save()


async def save_refresh_token(token: RefreshToken) -> RefreshToken:
    return await token.insert()


async def get_refresh_token(jti: str) -> RefreshToken | None:
    return await RefreshToken.find_one(RefreshToken.jti == jti)


async def revoke_refresh_token(token: RefreshToken) -> bool:
    revoked_at = utc_now()
    result = await RefreshToken.get_motor_collection().update_one(
        {"_id": token.id, "revoked": False},
        {"$set": {"revoked": True, "revoked_at": revoked_at, "updated_at": revoked_at}},
    )
    return result.matched_count == 1


async def revoke_all_for_user(user_id: str) -> None:
    revoked_at = utc_now()
    await RefreshToken.get_motor_collection().update_many(
        {"user_id": user_id, "revoked": False},
        {"$set": {"revoked": True, "revoked_at": revoked_at, "updated_at": revoked_at}},
    )