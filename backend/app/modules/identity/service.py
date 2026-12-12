from hashlib import sha256
from hmac import compare_digest

import anyio
from beanie import PydanticObjectId
from pymongo.errors import DuplicateKeyError

from app.core.base_document import utc_now
from app.core.exceptions import ApiException
from app.core.events import (
    ACCOUNT_DELETED,
    LOGIN_FAILED,
    LOGIN_SUCCESS,
    LOGOUT,
    REFRESH,
    REFRESH_REUSE_DETECTED,
    REGISTER,
    record_event,
)
from app.core.security import (
    _DUMMY_PASSWORD_HASH,
    create_access_token,
    create_refresh_token,
    decode_token,
    hash_password,
    hash_token,
    verify_password,
)
from app.modules.identity import repository
from app.modules.identity.models import RefreshToken, Role, User
from app.modules.profile.models import Profile
from app.modules.identity.schemas import (
    LoginRequest,
    RefreshRequest,
    SignupRequest,
    TokenResponse,
    UserResponse,
)


async def get_user_by_id(user_id: str) -> User | None:
    return await repository.get_user_by_id(user_id)


async def user_response(user: User) -> UserResponse:
    profile = await repository.get_profile_by_user_id(user.id)
    if profile is None:
        raise ApiException(status_code=404, code="PROFILE_NOT_FOUND", message="Profile was not found")
    return _user_response_for_profile(user, profile)


def _user_response_for_profile(user: User, profile: Profile) -> UserResponse:
    return UserResponse(
        id=str(user.id),
        email=user.email,
        full_name=profile.full_name,
        role=user.role,
        created_at=user.created_at,
    )


def _build_token_response(user: User, profile: Profile) -> tuple[TokenResponse, RefreshToken]:
    user_id = str(user.id)
    access_token, expires_in = create_access_token(user_id, user.role.value, user.token_version)
    refresh_token, jti, expires_at = create_refresh_token(user_id)
    stored_refresh_token = RefreshToken(
        user_id=user_id,
        jti=jti,
        token_hash=hash_token(refresh_token),
        expires_at=expires_at,
    )
    response = TokenResponse(
        access_token=access_token,
        refresh_token=refresh_token,
        expires_in=expires_in,
        user=_user_response_for_profile(user, profile),
    )
    return response, stored_refresh_token


async def _issue_tokens(user: User, profile: Profile | None = None) -> TokenResponse:
    if profile is None:
        profile = await repository.get_profile_by_user_id(user.id)
    if profile is None:
        raise ApiException(status_code=404, code="PROFILE_NOT_FOUND", message="Profile was not found")

    response, stored_refresh_token = _build_token_response(user, profile)
    await repository.save_refresh_token(stored_refresh_token)
    return response


async def _complete_existing_signup(user: User, request: SignupRequest) -> TokenResponse:
    if not await anyio.to_thread.run_sync(verify_password, request.password, user.password_hash):
        raise ApiException(status_code=409, code="EMAIL_EXISTS", message="Email is already registered")
    if not user.is_active:
        raise ApiException(status_code=403, code="ACCOUNT_DISABLED", message="Account is disabled")

    profile = await repository.get_profile_by_user_id(user.id)
    if profile is None:
        profile = await repository.create_profile_if_missing(
            Profile(id=user.id, full_name=request.full_name)
        )

    await repository.update_last_login(user.id, utc_now())
    response = await _issue_tokens(user, profile)
    await record_event(LOGIN_SUCCESS, user_id=str(user.id))
    return response


async def signup(request: SignupRequest) -> TokenResponse:
    email = str(request.email).strip().lower()
    existing_user = await repository.get_user_by_email(email)
    if existing_user is not None:
        return await _complete_existing_signup(existing_user, request)

    user = User(
        id=PydanticObjectId(),
        email=email,
        password_hash=await anyio.to_thread.run_sync(hash_password, request.password),
        role=Role.STUDENT,
    )
    profile = Profile(id=user.id, full_name=request.full_name)
    response, stored_refresh_token = _build_token_response(user, profile)
    try:
        await repository.create_user_with_profile(user, profile, stored_refresh_token)
    except DuplicateKeyError:
        existing_user = await repository.get_user_by_email(email)
        if existing_user is None:
            raise
        return await _complete_existing_signup(existing_user, request)

    await record_event(REGISTER, user_id=str(user.id))
    return response


async def login(request: LoginRequest) -> TokenResponse:
    email = str(request.email).strip().lower()
    user = await repository.get_user_by_email(email)
    if user is None:
        candidate = request.password.encode("utf-8")[:72].decode("utf-8", errors="ignore")
        await anyio.to_thread.run_sync(verify_password, candidate, _DUMMY_PASSWORD_HASH)
        await _record_login_failed(email)
        raise ApiException(
            status_code=401,
            code="INVALID_CREDENTIALS",
            message="Invalid email or password",
        )
    if not await anyio.to_thread.run_sync(verify_password, request.password, user.password_hash):
        await _record_login_failed(email, user_id=str(user.id))
        raise ApiException(
            status_code=401,
            code="INVALID_CREDENTIALS",
            message="Invalid email or password",
        )
    if not user.is_active:
        await _record_login_failed(email, user_id=str(user.id))
        raise ApiException(status_code=403, code="ACCOUNT_DISABLED", message="Account is disabled")

    await repository.update_last_login(user.id, utc_now())
    response = await _issue_tokens(user)
    await record_event(LOGIN_SUCCESS, user_id=str(user.id))
    return response


async def _record_login_failed(email: str, user_id: str | None = None) -> None:
    await record_event(
        LOGIN_FAILED,
        user_id=user_id,
        metadata={"email_sha256": sha256(email.encode("utf-8")).hexdigest()},
    )


async def refresh(request: RefreshRequest) -> TokenResponse:
    payload = decode_token(request.refresh_token, expected_type="refresh")
    user_id = payload.get("sub")
    jti = payload.get("jti")
    if not isinstance(user_id, str) or not user_id or not isinstance(jti, str) or not jti:
        raise ApiException(status_code=401, code="INVALID_TOKEN", message="Invalid or expired token")

    stored_token = await repository.get_refresh_token(jti)
    if (
        stored_token is None
        or stored_token.user_id != user_id
        or not compare_digest(stored_token.token_hash, hash_token(request.refresh_token))
        or stored_token.expires_at <= utc_now()
    ):
        raise ApiException(status_code=401, code="INVALID_TOKEN", message="Invalid or expired token")

    if stored_token.revoked:
        if not _was_recently_rotated(stored_token):
            await record_event(REFRESH_REUSE_DETECTED, user_id=user_id)
            await repository.revoke_all_for_user(user_id)
            raise ApiException(status_code=401, code="INVALID_TOKEN", message="Invalid or expired token")

        user = await repository.get_user_by_id(user_id)
        if user is None:
            raise ApiException(status_code=401, code="INVALID_TOKEN", message="Invalid or expired token")
        if not user.is_active:
            raise ApiException(status_code=403, code="ACCOUNT_DISABLED", message="Account is disabled")
        response = await _issue_tokens(user)
        await record_event(REFRESH, user_id=user_id)
        return response

    user = await repository.get_user_by_id(user_id)
    if user is None:
        raise ApiException(status_code=401, code="INVALID_TOKEN", message="Invalid or expired token")
    if not user.is_active:
        raise ApiException(status_code=403, code="ACCOUNT_DISABLED", message="Account is disabled")

    if not await repository.revoke_refresh_token(stored_token, rotated=True):
        latest_token = await repository.get_refresh_token(jti)
        if latest_token is None or not _was_recently_rotated(latest_token):
            await repository.revoke_all_for_user(user_id)
            await record_event(REFRESH_REUSE_DETECTED, user_id=user_id)
            raise ApiException(status_code=401, code="INVALID_TOKEN", message="Invalid or expired token")
        response = await _issue_tokens(user)
        await record_event(REFRESH, user_id=user_id)
        return response

    response = await _issue_tokens(user)
    await record_event(REFRESH, user_id=user_id)
    return response


def _was_recently_rotated(token: RefreshToken) -> bool:
    rotated_at = token.rotated_at
    if rotated_at is None:
        return False
    age_seconds = (utc_now() - rotated_at).total_seconds()
    return 0 <= age_seconds < 30


async def logout(user_id: str, refresh_token: str | None = None) -> None:
    if refresh_token is None:
        await repository.revoke_all_for_user(user_id)
        await record_event(LOGOUT, user_id=user_id)
        return

    payload = decode_token(refresh_token, expected_type="refresh")
    token_user_id = payload.get("sub")
    jti = payload.get("jti")
    if token_user_id != user_id or not isinstance(jti, str) or not jti:
        raise ApiException(status_code=401, code="INVALID_TOKEN", message="Invalid or expired token")

    stored_token = await repository.get_refresh_token(jti)
    if (
        stored_token is None
        or stored_token.user_id != user_id
        or not compare_digest(stored_token.token_hash, hash_token(refresh_token))
        or stored_token.expires_at <= utc_now()
    ):
        raise ApiException(status_code=401, code="INVALID_TOKEN", message="Invalid or expired token")

    if stored_token.revoked or not await repository.revoke_refresh_token(stored_token):
        raise ApiException(status_code=401, code="INVALID_TOKEN", message="Invalid or expired token")
    await record_event(LOGOUT, user_id=user_id)


async def delete_account(user: User) -> None:
    user_id = str(user.id)
    if not await repository.delete_account(user_id):
        raise ApiException(status_code=404, code="ACCOUNT_NOT_FOUND", message="Account no longer exists")
    await record_event(ACCOUNT_DELETED, user_id=user_id)