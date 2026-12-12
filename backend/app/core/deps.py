from fastapi import Depends
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

from app.core.exceptions import ApiException
from app.core.security import decode_token
from app.modules.identity.models import Role, User
from app.modules.identity.service import get_user_by_id

bearer_scheme = HTTPBearer(auto_error=False)


async def get_current_user(
    credentials: HTTPAuthorizationCredentials | None = Depends(bearer_scheme),
) -> User:
    if credentials is None:
        raise ApiException(
            status_code=401,
            code="UNAUTHORIZED",
            message="Authentication required",
            headers={"WWW-Authenticate": "Bearer"},
        )

    payload = decode_token(credentials.credentials, expected_type="access")
    user_id = payload.get("sub")
    if not isinstance(user_id, str) or not user_id:
        raise ApiException(
            status_code=401,
            code="INVALID_TOKEN",
            message="Invalid or expired token",
            headers={"WWW-Authenticate": "Bearer"},
        )

    user = await get_user_by_id(user_id)
    if user is None:
        raise ApiException(
            status_code=401,
            code="UNAUTHORIZED",
            message="User account was not found",
            headers={"WWW-Authenticate": "Bearer"},
        )
    if payload.get("ver", 0) != user.token_version:
        raise ApiException(
            status_code=401,
            code="INVALID_TOKEN",
            message="Invalid or expired token",
            headers={"WWW-Authenticate": "Bearer"},
        )
    if not user.is_active:
        raise ApiException(status_code=403, code="ACCOUNT_DISABLED", message="Account is disabled")
    return user


def require_role(*roles: Role | str):
    if not roles:
        raise ValueError("At least one role is required")

    allowed_roles = {role.value if isinstance(role, Role) else role for role in roles}

    async def role_checker(current_user: User = Depends(get_current_user)) -> User:
        current_role = current_user.role.value if isinstance(current_user.role, Role) else current_user.role
        if current_role not in allowed_roles:
            raise ApiException(status_code=403, code="FORBIDDEN", message="Insufficient permissions")
        return current_user

    return role_checker