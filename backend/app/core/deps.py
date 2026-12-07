from typing import Any

from fastapi import Depends
from fastapi.security import OAuth2PasswordBearer
from jose import JWTError

from app.core.exceptions import ApiException
from app.core.security import decode_token

oauth2_scheme = OAuth2PasswordBearer(tokenUrl="/api/v1/identity/login")


async def get_current_user(token: str = Depends(oauth2_scheme)) -> dict[str, Any]:
    try:
        payload = decode_token(token)
    except JWTError as exc:
        raise ApiException(
            status_code=401,
            code="INVALID_TOKEN",
            message="Could not validate credentials",
            headers={"WWW-Authenticate": "Bearer"},
        ) from exc

    if not payload.get("sub") or payload.get("type") != "access":
        raise ApiException(
            status_code=401,
            code="INVALID_TOKEN",
            message="Could not validate credentials",
            headers={"WWW-Authenticate": "Bearer"},
        )
    return payload


def require_role(*roles: str):
    if not roles:
        raise ValueError("At least one role is required")

    async def role_checker(current_user: dict[str, Any] = Depends(get_current_user)) -> dict[str, Any]:
        user_roles = current_user.get("roles", [])
        if isinstance(user_roles, str):
            user_roles = [user_roles]
        if current_user.get("role"):
            user_roles = [*user_roles, current_user["role"]]
        if not set(roles).intersection(user_roles):
            raise ApiException(status_code=403, code="FORBIDDEN", message="Insufficient permissions")
        return current_user

    return role_checker