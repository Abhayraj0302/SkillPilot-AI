import hashlib
from datetime import datetime, timedelta, timezone
from uuid import uuid4

import bcrypt
from jose import jwt
from jose.exceptions import JWTError

from app.core.config import settings
from app.core.exceptions import ApiException

_DUMMY_PASSWORD_HASH = "$2b$12$wwNmvmGsZLHsV/SnJceZZ.1sjm7R6uZvrh6wjJiAZwPlmN3RdTCkK"
_REQUIRED_CLAIMS = ("sub", "iat", "exp", "jti")


def hash_password(password: str) -> str:
    password_bytes = password.encode("utf-8")
    if len(password_bytes) > 72:
        raise ApiException(
            status_code=422,
            code="VALIDATION_ERROR",
            message="Password must be at most 72 UTF-8 bytes",
            details=[
                {
                    "location": ["body", "password"],
                    "message": "Password must be at most 72 UTF-8 bytes",
                    "type": "value_error",
                }
            ],
        )
    return bcrypt.hashpw(password_bytes, bcrypt.gensalt()).decode("utf-8")


def verify_password(password: str, password_hash: str) -> bool:
    try:
        password_bytes = password.encode("utf-8")
        matches = bcrypt.checkpw(password_bytes[:72], password_hash.encode("utf-8"))
        return matches and len(password_bytes) <= 72
    except (TypeError, ValueError):
        return False


def create_access_token(user_id: str, role: str, token_version: int = 0) -> tuple[str, int]:
    now = datetime.now(timezone.utc)
    expires_in = settings.ACCESS_TOKEN_MINUTES * 60
    expires_at = now + timedelta(seconds=expires_in)
    token = jwt.encode(
        {
            "sub": str(user_id),
            "type": "access",
            "role": role,
            "ver": token_version,
            "iat": int(now.timestamp()),
            "exp": int(expires_at.timestamp()),
            "jti": uuid4().hex,
        },
        settings.JWT_SECRET,
        algorithm=settings.JWT_ALGORITHM,
    )
    return token, expires_in


def create_refresh_token(user_id: str) -> tuple[str, str, datetime]:
    now = datetime.now(timezone.utc)
    expires_at = now + timedelta(days=settings.REFRESH_TOKEN_DAYS)
    jti = uuid4().hex
    token = jwt.encode(
        {
            "sub": str(user_id),
            "type": "refresh",
            "iat": int(now.timestamp()),
            "exp": int(expires_at.timestamp()),
            "jti": jti,
        },
        settings.JWT_SECRET,
        algorithm=settings.JWT_ALGORITHM,
    )
    return token, jti, expires_at


def decode_token(token: str, expected_type: str) -> dict[str, object]:
    try:
        payload = jwt.decode(
            token,
            settings.JWT_SECRET,
            algorithms=[settings.JWT_ALGORITHM],
            options={f"require_{claim}": True for claim in _REQUIRED_CLAIMS},
        )
    except (JWTError, TypeError, ValueError) as exc:
        raise ApiException(status_code=401, code="INVALID_TOKEN", message="Invalid or expired token") from exc

    if payload.get("type") != expected_type:
        raise ApiException(status_code=401, code="INVALID_TOKEN", message="Invalid or expired token")
    return payload


def hash_token(token: str) -> str:
    return hashlib.sha256(token.encode("utf-8")).hexdigest()