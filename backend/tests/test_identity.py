from datetime import datetime, timedelta, timezone
from threading import get_ident
from types import SimpleNamespace
from unittest.mock import AsyncMock, Mock, call

from beanie import PydanticObjectId
import pytest
from fastapi.security import HTTPAuthorizationCredentials
from fastapi.testclient import TestClient
from pymongo.errors import DuplicateKeyError

from app.core.deps import get_current_user, require_role
from app.core.config import settings
from app.core.exceptions import ApiException
from app.core.rate_limit import rate_limiter
from app.core.responses import ErrorResponse
from app.core.security import (
    _DUMMY_PASSWORD_HASH,
    create_access_token,
    create_refresh_token,
    decode_token,
    hash_password,
    hash_token,
    verify_password,
)
from app.modules.identity import service
from app.modules.identity.models import RefreshToken, Role, User
from app.modules.profile.models import Profile
from app.modules.identity.schemas import (
    LoginRequest,
    RefreshRequest,
    SignupRequest,
    TokenResponse,
    UserResponse,
)


def build_user(**values: object) -> User:
    now = datetime.now(timezone.utc)
    values.setdefault("id", PydanticObjectId())
    values.setdefault("created_at", now)
    values.setdefault("updated_at", now)
    values.setdefault("is_active", True)
    values.setdefault("last_login_at", None)
    values["role"] = Role(values.get("role", Role.STUDENT))
    return User.model_construct(**values)


def make_user(password: str = "StudentPass123") -> User:
    return build_user(
        email="student@example.com",
        password_hash=hash_password(password),
        role=Role.STUDENT,
    )


def build_profile(user_id: PydanticObjectId, full_name: str = "Student User") -> Profile:
    return Profile.model_construct(
        id=user_id,
        full_name=full_name,
        skills=[],
        updated_at=datetime.now(timezone.utc),
    )


@pytest.fixture(autouse=True)
def initialize_beanie_document_settings(monkeypatch: pytest.MonkeyPatch) -> None:
    for document in (User, Profile, RefreshToken):
        monkeypatch.setattr(
            document,
            "get_settings",
            classmethod(lambda cls: SimpleNamespace(motor_collection=object())),
        )


def test_user_model_does_not_store_profile_fields_or_update_history() -> None:
    assert not {
        "full_name",
        "metadata",
        "profile_version",
        "profile_update_operations",
    }.intersection(User.model_fields)


@pytest.mark.asyncio
async def test_get_user_by_id_returns_none_for_invalid_object_id() -> None:
    assert await service.repository.get_user_by_id("None") is None


def build_refresh_token(**values: object) -> RefreshToken:
    now = datetime.now(timezone.utc)
    values.setdefault("id", PydanticObjectId())
    values.setdefault("created_at", now)
    values.setdefault("updated_at", now)
    values.setdefault("revoked", False)
    values.setdefault("revoked_at", None)
    values.setdefault("rotated_at", None)
    return RefreshToken.model_construct(**values)


def test_signup_schema_enforces_student_scope_and_password_rules() -> None:
    request = SignupRequest(
        email="  Student@example.com  ",
        password="StudentPass123",
        full_name="  Student User  ",
    )

    assert str(request.email) == "Student@example.com"
    assert "role" not in request.model_dump()
    assert request.full_name == "Student User"

    with pytest.raises(ValueError):
        SignupRequest(
            email="student@example.com",
            password="StudentPass123",
            full_name="Student User",
            role="student",
        )
    with pytest.raises(ValueError):
        SignupRequest(
            email="student@example.com",
            password="onlyletters",
            full_name="Student User",
        )

    with pytest.raises(ValueError):
        SignupRequest(
            email="student@example.com",
            password="A1" + "é" * 36,
            full_name="Student User",
        )


def test_signup_schema_accepts_password_at_72_utf8_bytes() -> None:
    request = SignupRequest(
        email="student@example.com",
        password="A1" + "é" * 35,
        full_name="Student User",
    )

    assert len(request.password.encode("utf-8")) == 72


def test_signup_schema_rejects_22_character_emoji_password() -> None:
    password = "A1" + "😀" * 20

    assert len(password) == 22
    with pytest.raises(ValueError, match="72 UTF-8 bytes"):
        SignupRequest(
            email="student@example.com",
            password=password,
            full_name="Student User",
        )


def test_signup_emoji_password_returns_field_validation_error(client: TestClient) -> None:
    response = client.post(
        "/api/v1/auth/register",
        json={
            "email": "emoji@example.com",
            "password": "A1" + "😀" * 20,
            "full_name": "Emoji User",
        },
    )

    assert response.status_code == 422
    assert response.json()["success"] is False
    assert response.json()["error"]["code"] == "VALIDATION_ERROR"
    assert response.json()["error"]["details"][0]["location"] == ["body", "password"]
    assert "72 UTF-8 bytes" in response.json()["error"]["details"][0]["message"]


@pytest.mark.asyncio
async def test_signup_persists_user_and_hashed_refresh_token(monkeypatch: pytest.MonkeyPatch) -> None:
    created_accounts: list[tuple[User, Profile, RefreshToken]] = []
    saved_tokens: list[RefreshToken] = []
    main_thread_id = get_ident()
    hash_thread_ids: list[int] = []

    def hash_on_worker(password: str) -> str:
        hash_thread_ids.append(get_ident())
        return hash_password(password)

    monkeypatch.setattr(service, "hash_password", hash_on_worker)
    monkeypatch.setattr(service, "RefreshToken", build_refresh_token)
    monkeypatch.setattr(service.repository, "get_user_by_email", AsyncMock(return_value=None))

    async def create_user_with_profile(
        user: User,
        profile: Profile,
        refresh_token: RefreshToken,
    ) -> User:
        created_accounts.append((user, profile, refresh_token))
        saved_tokens.append(refresh_token)
        return user

    monkeypatch.setattr(service.repository, "create_user_with_profile", create_user_with_profile)
    get_profile = AsyncMock()
    monkeypatch.setattr(service.repository, "get_profile_by_user_id", get_profile)

    response = await service.signup(
        SignupRequest(
            email="Student@Example.com",
            password="StudentPass123",
            full_name="Student User",
        )
    )

    assert len(created_accounts) == 1
    user, profile, refresh_token = created_accounts[0]
    assert user.email == "student@example.com"
    assert user.id is not None
    assert profile.id == user.id
    assert profile.full_name == "Student User"
    assert verify_password("StudentPass123", user.password_hash)
    assert response.user.email == "student@example.com"
    assert response.user.full_name == "Student User"
    access_payload = decode_token(response.access_token, "access")
    assert access_payload["role"] == "student"
    assert access_payload["sub"] == str(user.id)
    assert len(hash_thread_ids) == 1
    assert hash_thread_ids[0] != main_thread_id
    assert len(saved_tokens) == 1
    assert refresh_token.token_hash == hash_token(response.refresh_token)
    get_profile.assert_not_awaited()


@pytest.mark.asyncio
async def test_signup_handles_duplicate_email_race(monkeypatch: pytest.MonkeyPatch) -> None:
    existing_user = make_user()
    monkeypatch.setattr(service, "User", build_user)
    monkeypatch.setattr(
        service.repository,
        "get_user_by_email",
        AsyncMock(side_effect=[None, existing_user]),
    )
    monkeypatch.setattr(
        service.repository,
        "create_user_with_profile",
        AsyncMock(side_effect=DuplicateKeyError("duplicate email")),
    )
    monkeypatch.setattr(
        service.repository,
        "get_profile_by_user_id",
        AsyncMock(return_value=build_profile(existing_user.id)),
    )
    monkeypatch.setattr(service.repository, "update_last_login", AsyncMock())
    monkeypatch.setattr(service.repository, "save_refresh_token", AsyncMock())
    monkeypatch.setattr(service, "RefreshToken", build_refresh_token)
    monkeypatch.setattr(service, "record_event", AsyncMock())

    response = await service.signup(
        SignupRequest(
            email="student@example.com",
            password="StudentPass123",
            full_name="Student User",
        )
    )

    assert response.user.id == str(existing_user.id)


@pytest.mark.asyncio
async def test_signup_does_not_misreport_non_email_duplicate_key(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    monkeypatch.setattr(service, "User", build_user)
    monkeypatch.setattr(service.repository, "get_user_by_email", AsyncMock(return_value=None))
    monkeypatch.setattr(
        service.repository,
        "create_user_with_profile",
        AsyncMock(side_effect=DuplicateKeyError("duplicate token id")),
    )

    with pytest.raises(DuplicateKeyError):
        await service.signup(
            SignupRequest(
                email="student@example.com",
                password="StudentPass123",
                full_name="Student User",
            )
        )


@pytest.mark.asyncio
async def test_signup_rejects_existing_email_with_wrong_password(monkeypatch: pytest.MonkeyPatch) -> None:
    existing_user = make_user()
    create_user_with_profile = AsyncMock()
    monkeypatch.setattr(service.repository, "get_user_by_email", AsyncMock(return_value=existing_user))
    monkeypatch.setattr(service.repository, "create_user_with_profile", create_user_with_profile)

    with pytest.raises(ApiException) as error:
        await service.signup(
            SignupRequest(
                email="student@example.com",
                password="WrongPass123",
                full_name="Student User",
            )
        )

    assert error.value.status_code == 409
    assert error.value.code == "EMAIL_EXISTS"
    create_user_with_profile.assert_not_awaited()


@pytest.mark.asyncio
async def test_signup_retry_with_existing_credentials_issues_tokens(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    user = make_user()
    profile = build_profile(user.id)
    saved_tokens: list[RefreshToken] = []
    update_last_login = AsyncMock()
    record_event = AsyncMock()
    monkeypatch.setattr(service.repository, "get_user_by_email", AsyncMock(return_value=user))
    monkeypatch.setattr(service.repository, "get_profile_by_user_id", AsyncMock(return_value=profile))
    monkeypatch.setattr(service.repository, "update_last_login", update_last_login)
    monkeypatch.setattr(service.repository, "create_user_with_profile", AsyncMock())
    monkeypatch.setattr(
        service.repository,
        "save_refresh_token",
        AsyncMock(side_effect=lambda token: saved_tokens.append(token) or token),
    )
    monkeypatch.setattr(service, "record_event", record_event)

    response = await service.signup(
        SignupRequest(
            email="student@example.com",
            password="StudentPass123",
            full_name="A Different Name",
        )
    )

    assert response.user.id == str(user.id)
    assert response.user.full_name == profile.full_name
    assert len(saved_tokens) == 1
    assert saved_tokens[0].token_hash == hash_token(response.refresh_token)
    update_last_login.assert_awaited_once()
    record_event.assert_awaited_once_with(service.LOGIN_SUCCESS, user_id=str(user.id))


@pytest.mark.asyncio
async def test_signup_retry_repairs_missing_profile(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    user = make_user()
    created_profiles: list[Profile] = []
    monkeypatch.setattr(service.repository, "get_user_by_email", AsyncMock(return_value=user))
    monkeypatch.setattr(service.repository, "get_profile_by_user_id", AsyncMock(return_value=None))
    monkeypatch.setattr(
        service.repository,
        "create_profile_if_missing",
        AsyncMock(side_effect=lambda profile: created_profiles.append(profile) or profile),
    )
    monkeypatch.setattr(service.repository, "update_last_login", AsyncMock())
    monkeypatch.setattr(service.repository, "save_refresh_token", AsyncMock())
    monkeypatch.setattr(service, "record_event", AsyncMock())

    response = await service.signup(
        SignupRequest(
            email="student@example.com",
            password="StudentPass123",
            full_name="Recovered Profile",
        )
    )

    assert response.user.full_name == "Recovered Profile"
    assert len(created_profiles) == 1
    assert created_profiles[0].id == user.id


@pytest.mark.asyncio
async def test_login_uses_same_error_for_unknown_email_and_bad_password(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    get_user = AsyncMock(side_effect=[None, make_user()])
    monkeypatch.setattr(service.repository, "get_user_by_email", get_user)

    for email, password in (
        ("missing@example.com", "StudentPass123"),
        ("student@example.com", "wrong-password"),
    ):
        with pytest.raises(ApiException) as error:
            await service.login(LoginRequest(email=email, password=password))
        assert error.value.status_code == 401
        assert error.value.code == "INVALID_CREDENTIALS"
        assert error.value.message == "Invalid email or password"


@pytest.mark.asyncio
async def test_login_performs_dummy_bcrypt_verification_for_unknown_email(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    verify = Mock(return_value=False)
    monkeypatch.setattr(service.repository, "get_user_by_email", AsyncMock(return_value=None))
    monkeypatch.setattr(service, "verify_password", verify)

    with pytest.raises(ApiException) as error:
        await service.login(LoginRequest(email="missing@example.com", password="StudentPass123"))

    assert error.value.status_code == 401
    verify.assert_called_once_with("StudentPass123", _DUMMY_PASSWORD_HASH)


@pytest.mark.asyncio
async def test_login_updates_last_login_and_issues_tokens(monkeypatch: pytest.MonkeyPatch) -> None:
    user = make_user()
    main_thread_id = get_ident()
    verify_thread_ids: list[int] = []

    def verify_on_worker(password: str, password_hash: str) -> bool:
        verify_thread_ids.append(get_ident())
        return verify_password(password, password_hash)

    monkeypatch.setattr(service.repository, "get_user_by_email", AsyncMock(return_value=user))
    monkeypatch.setattr(
        service.repository,
        "get_profile_by_user_id",
        AsyncMock(return_value=build_profile(user.id)),
    )
    update_last_login = AsyncMock()
    monkeypatch.setattr(service.repository, "update_last_login", update_last_login, raising=False)
    monkeypatch.setattr(service, "verify_password", verify_on_worker)
    monkeypatch.setattr(service, "RefreshToken", build_refresh_token)
    monkeypatch.setattr(service.repository, "save_refresh_token", AsyncMock())

    response = await service.login(LoginRequest(email=user.email, password="StudentPass123"))

    assert response.user.id == str(user.id)
    assert decode_token(response.access_token, "access")["sub"] == str(user.id)
    assert len(verify_thread_ids) == 1
    assert verify_thread_ids[0] != main_thread_id
    update_last_login.assert_awaited_once()
    assert update_last_login.await_args.args[0] == user.id
    assert update_last_login.await_args.args[1].tzinfo == timezone.utc
    assert user.last_login_at is None
    assert not hasattr(service.repository, "save_user")


@pytest.mark.asyncio
async def test_update_last_login_changes_only_last_login_at(monkeypatch: pytest.MonkeyPatch) -> None:
    collection = SimpleNamespace(update_one=AsyncMock())
    monkeypatch.setattr(User, "get_motor_collection", classmethod(lambda cls: collection))
    user_id = PydanticObjectId()
    last_login_at = datetime.now(timezone.utc)

    await service.repository.update_last_login(user_id, last_login_at)

    collection.update_one.assert_awaited_once_with(
        {"_id": user_id},
        {"$set": {"last_login_at": last_login_at}},
    )


@pytest.mark.asyncio
async def test_login_rejects_disabled_account(monkeypatch: pytest.MonkeyPatch) -> None:
    user = make_user()
    user.is_active = False
    monkeypatch.setattr(service.repository, "get_user_by_email", AsyncMock(return_value=user))

    with pytest.raises(ApiException) as error:
        await service.login(LoginRequest(email=user.email, password="StudentPass123"))

    assert error.value.status_code == 403
    assert error.value.code == "ACCOUNT_DISABLED"


@pytest.mark.asyncio
async def test_refresh_rotates_persisted_token(monkeypatch: pytest.MonkeyPatch) -> None:
    user = make_user()
    refresh_token, jti, expires_at = create_refresh_token(str(user.id))
    stored_token = build_refresh_token(
        user_id=str(user.id),
        jti=jti,
        token_hash=hash_token(refresh_token),
        expires_at=expires_at,
    )
    monkeypatch.setattr(service, "RefreshToken", build_refresh_token)
    monkeypatch.setattr(service.repository, "get_refresh_token", AsyncMock(return_value=stored_token))
    monkeypatch.setattr(service.repository, "get_user_by_id", AsyncMock(return_value=user))
    monkeypatch.setattr(
        service.repository,
        "get_profile_by_user_id",
        AsyncMock(return_value=build_profile(user.id)),
    )
    monkeypatch.setattr(service.repository, "revoke_refresh_token", AsyncMock(return_value=True))
    monkeypatch.setattr(service.repository, "save_refresh_token", AsyncMock())

    response = await service.refresh(RefreshRequest(refresh_token=refresh_token))

    assert response.user.id == str(user.id)
    assert decode_token(response.refresh_token, "refresh")["jti"] != jti
    service.repository.revoke_refresh_token.assert_awaited_once_with(stored_token, rotated=True)
    service.repository.save_refresh_token.assert_awaited_once()


@pytest.mark.asyncio
async def test_refresh_rejects_replayed_token_and_revokes_user_sessions(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    user = make_user()
    refresh_token, jti, expires_at = create_refresh_token(str(user.id))
    stored_token = build_refresh_token(
        user_id=str(user.id),
        jti=jti,
        token_hash=hash_token(refresh_token),
        expires_at=expires_at,
        revoked=True,
        revoked_at=datetime.now(timezone.utc) - timedelta(seconds=31),
        rotated_at=datetime.now(timezone.utc) - timedelta(seconds=31),
    )
    revoke_all = AsyncMock()
    monkeypatch.setattr(service.repository, "get_refresh_token", AsyncMock(return_value=stored_token))
    monkeypatch.setattr(service.repository, "revoke_all_for_user", revoke_all)

    with pytest.raises(ApiException) as error:
        await service.refresh(RefreshRequest(refresh_token=refresh_token))

    assert error.value.status_code == 401
    assert error.value.code == "INVALID_TOKEN"
    revoke_all.assert_awaited_once_with(str(user.id))


@pytest.mark.asyncio
async def test_refresh_replay_within_thirty_second_rotation_grace_issues_new_pair(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    user = make_user()
    refresh_token, jti, expires_at = create_refresh_token(str(user.id))
    stored_token = build_refresh_token(
        user_id=str(user.id),
        jti=jti,
        token_hash=hash_token(refresh_token),
        expires_at=expires_at,
        revoked=True,
        revoked_at=datetime.now(timezone.utc) - timedelta(seconds=5),
        rotated_at=datetime.now(timezone.utc) - timedelta(seconds=5),
    )
    revoke_all = AsyncMock()
    save_refresh_token = AsyncMock()
    monkeypatch.setattr(service, "RefreshToken", build_refresh_token)
    monkeypatch.setattr(service.repository, "get_refresh_token", AsyncMock(return_value=stored_token))
    monkeypatch.setattr(service.repository, "get_user_by_id", AsyncMock(return_value=user))
    monkeypatch.setattr(
        service.repository,
        "get_profile_by_user_id",
        AsyncMock(return_value=build_profile(user.id)),
    )
    monkeypatch.setattr(service.repository, "save_refresh_token", save_refresh_token)
    monkeypatch.setattr(service.repository, "revoke_all_for_user", revoke_all)

    response = await service.refresh(RefreshRequest(refresh_token=refresh_token))

    assert response.user.id == str(user.id)
    assert response.refresh_token != refresh_token
    assert decode_token(response.refresh_token, "refresh")["sub"] == str(user.id)
    save_refresh_token.assert_awaited_once()
    revoke_all.assert_not_awaited()


@pytest.mark.asyncio
async def test_refresh_race_loser_does_not_revoke_other_sessions(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    user = make_user()
    refresh_token, jti, expires_at = create_refresh_token(str(user.id))
    current_token = build_refresh_token(
        user_id=str(user.id),
        jti=jti,
        token_hash=hash_token(refresh_token),
        expires_at=expires_at,
    )
    newly_revoked_token = build_refresh_token(
        user_id=str(user.id),
        jti=jti,
        token_hash=hash_token(refresh_token),
        expires_at=expires_at,
        revoked=True,
        revoked_at=datetime.now(timezone.utc),
        rotated_at=datetime.now(timezone.utc),
    )
    get_refresh_token = AsyncMock(side_effect=[current_token, newly_revoked_token])
    revoke_all = AsyncMock()
    monkeypatch.setattr(service.repository, "get_refresh_token", get_refresh_token)
    monkeypatch.setattr(service.repository, "get_user_by_id", AsyncMock(return_value=user))
    monkeypatch.setattr(
        service.repository,
        "get_profile_by_user_id",
        AsyncMock(return_value=build_profile(user.id)),
    )
    monkeypatch.setattr(service, "RefreshToken", build_refresh_token)
    monkeypatch.setattr(service.repository, "save_refresh_token", AsyncMock())
    monkeypatch.setattr(service.repository, "revoke_refresh_token", AsyncMock(return_value=False))
    monkeypatch.setattr(service.repository, "revoke_all_for_user", revoke_all)

    response = await service.refresh(RefreshRequest(refresh_token=refresh_token))

    assert response.user.id == str(user.id)
    assert get_refresh_token.await_count == 2
    revoke_all.assert_not_awaited()


@pytest.mark.asyncio
async def test_revoke_all_for_user_uses_one_update_many(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    collection = Mock()
    collection.update_many = AsyncMock()
    user_collection = Mock()
    user_collection.update_one = AsyncMock()
    monkeypatch.setattr(
        RefreshToken,
        "get_motor_collection",
        classmethod(lambda cls: collection),
    )
    monkeypatch.setattr(
        User,
        "get_motor_collection",
        classmethod(lambda cls: user_collection),
    )

    await service.repository.revoke_all_for_user("user-id")

    user_collection.update_one.assert_not_awaited()
    collection.update_many.assert_awaited_once()
    query, update = collection.update_many.await_args.args
    assert query == {"user_id": "user-id"}
    assert update["$set"]["revoked"] is True
    assert update["$set"]["revoked_at"].tzinfo is not None
    assert update["$set"]["updated_at"] == update["$set"]["revoked_at"]
    assert update["$set"]["rotated_at"] is None


@pytest.mark.asyncio
async def test_revoke_all_for_user_bumps_access_token_version(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    collection = Mock()
    collection.update_many = AsyncMock()
    user_collection = Mock()
    user_collection.update_one = AsyncMock()
    monkeypatch.setattr(RefreshToken, "get_motor_collection", classmethod(lambda cls: collection))
    monkeypatch.setattr(User, "get_motor_collection", classmethod(lambda cls: user_collection))
    user_id = PydanticObjectId()

    await service.repository.revoke_all_for_user(str(user_id))

    query, update = user_collection.update_one.await_args.args
    assert query == {"_id": user_id}
    assert update["$inc"] == {"token_version": 1}
    collection.update_many.assert_awaited_once()


@pytest.mark.asyncio
async def test_current_user_rejects_access_token_from_older_version(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    user = build_user(email="student@example.com", password_hash="unused", token_version=2)
    stale_token, _ = create_access_token(str(user.id), user.role.value, 1)
    current_token, _ = create_access_token(str(user.id), user.role.value, 2)
    monkeypatch.setattr("app.core.deps.get_user_by_id", AsyncMock(return_value=user))

    with pytest.raises(ApiException) as error:
        await get_current_user(HTTPAuthorizationCredentials(scheme="Bearer", credentials=stale_token))
    assert error.value.status_code == 401
    assert error.value.code == "INVALID_TOKEN"
    assert await get_current_user(
        HTTPAuthorizationCredentials(scheme="Bearer", credentials=current_token)
    ) is user


def test_decode_token_rejects_tokens_missing_required_claims() -> None:
    from jose import jwt

    now = int(datetime.now(timezone.utc).timestamp())
    claims = {"sub": "user-id", "type": "access", "iat": now, "exp": now + 60, "jti": "token-id"}
    for missing in ("sub", "iat", "exp", "jti"):
        token = jwt.encode(
            {key: value for key, value in claims.items() if key != missing},
            settings.JWT_SECRET,
            algorithm=settings.JWT_ALGORITHM,
        )
        with pytest.raises(ApiException) as error:
            decode_token(token, "access")
        assert error.value.code == "INVALID_TOKEN", missing


@pytest.mark.asyncio
async def test_logout_with_refresh_token_revokes_only_that_session(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    user = make_user()
    refresh_token, jti, expires_at = create_refresh_token(str(user.id))
    stored_token = build_refresh_token(
        user_id=str(user.id),
        jti=jti,
        token_hash=hash_token(refresh_token),
        expires_at=expires_at,
    )
    revoke_one = AsyncMock(return_value=True)
    revoke_all = AsyncMock()
    monkeypatch.setattr(service.repository, "get_refresh_token", AsyncMock(return_value=stored_token))
    monkeypatch.setattr(service.repository, "revoke_refresh_token", revoke_one)
    monkeypatch.setattr(service.repository, "revoke_all_for_user", revoke_all)

    await service.logout(str(user.id), refresh_token)

    revoke_one.assert_awaited_once_with(stored_token)
    revoke_all.assert_not_awaited()


@pytest.mark.asyncio
async def test_logout_without_refresh_token_revokes_all_sessions(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    revoke_all = AsyncMock()
    monkeypatch.setattr(service.repository, "revoke_all_for_user", revoke_all)

    await service.logout("user-id")

    revoke_all.assert_awaited_once_with("user-id")


@pytest.mark.asyncio
async def test_logout_with_revoked_session_does_not_revoke_other_sessions(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    user = make_user()
    refresh_token, jti, expires_at = create_refresh_token(str(user.id))
    stored_token = build_refresh_token(
        user_id=str(user.id),
        jti=jti,
        token_hash=hash_token(refresh_token),
        expires_at=expires_at,
        revoked=True,
    )
    revoke_all = AsyncMock()
    monkeypatch.setattr(service.repository, "get_refresh_token", AsyncMock(return_value=stored_token))
    monkeypatch.setattr(service.repository, "revoke_all_for_user", revoke_all)

    with pytest.raises(ApiException) as error:
        await service.logout(str(user.id), refresh_token)

    assert error.value.status_code == 401
    revoke_all.assert_not_awaited()


@pytest.mark.asyncio
async def test_logout_rejects_another_users_refresh_token(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    current_user = make_user()
    other_user = make_user()
    refresh_token, _, _ = create_refresh_token(str(other_user.id))
    get_refresh_token = AsyncMock()
    revoke_all = AsyncMock()
    monkeypatch.setattr(service.repository, "get_refresh_token", get_refresh_token)
    monkeypatch.setattr(service.repository, "revoke_all_for_user", revoke_all)

    with pytest.raises(ApiException) as error:
        await service.logout(str(current_user.id), refresh_token)

    assert error.value.status_code == 401
    get_refresh_token.assert_not_awaited()
    revoke_all.assert_not_awaited()


def test_identity_routes_return_wrapped_token_responses(
    client: TestClient,
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    response_data = TokenResponse(
        access_token="access-token",
        refresh_token="refresh-token",
        expires_in=900,
        user=UserResponse(
            id="user-id",
            email="student@example.com",
            full_name="Student User",
            role=Role.STUDENT,
            created_at=datetime.now(timezone.utc),
        ),
    )
    signup = AsyncMock(return_value=response_data)
    login = AsyncMock(return_value=response_data)
    refresh = AsyncMock(return_value=response_data)
    monkeypatch.setattr(service, "signup", signup)
    monkeypatch.setattr(service, "login", login)
    monkeypatch.setattr(service, "refresh", refresh)

    signup_response = client.post(
        "/api/v1/auth/register",
        json={
            "email": "student@example.com",
            "password": "StudentPass123",
            "full_name": "Student User",
        },
    )
    login_response = client.post(
        "/api/v1/auth/login",
        json={"email": "student@example.com", "password": "StudentPass123"},
    )
    refresh_response = client.post(
        "/api/v1/auth/refresh",
        json={"refresh_token": "refresh-token"},
    )

    assert signup_response.status_code == 201
    assert login_response.status_code == 200
    assert refresh_response.status_code == 200
    assert signup_response.json()["success"] is True
    assert signup_response.json()["message"] is None
    assert signup_response.json()["data"]["expires_in"] == 900
    assert signup_response.json()["data"]["user"]["role"] == "student"
    assert refresh_response.json()["data"]["refresh_token"] == "refresh-token"
    assert "password_hash" not in signup_response.json()["data"]["user"]
    signup.assert_awaited_once()
    login.assert_awaited_once()
    refresh.assert_awaited_once()


def test_current_user_route_requires_bearer_token(
    client: TestClient,
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    user = make_user()
    token, _ = create_access_token(str(user.id), user.role.value)
    monkeypatch.setattr("app.core.deps.get_user_by_id", AsyncMock(return_value=user))
    monkeypatch.setattr(
        service.repository,
        "get_profile_by_user_id",
        AsyncMock(return_value=build_profile(user.id)),
    )
    logout = AsyncMock()
    monkeypatch.setattr(service, "logout", logout)

    missing_token = client.get("/api/v1/auth/me")
    profile = client.get(
        "/api/v1/auth/me",
        headers={"Authorization": f"Bearer {token}"},
    )
    logout_response = client.post(
        "/api/v1/auth/logout",
        headers={"Authorization": f"Bearer {token}"},
    )
    session_logout_response = client.post(
        "/api/v1/auth/logout",
        headers={"Authorization": f"Bearer {token}"},
        json={"refresh_token": "refresh-token"},
    )

    assert missing_token.status_code == 401
    assert missing_token.json().keys() == {"success", "error"}
    assert missing_token.json()["error"].keys() == {"code", "message", "details"}
    assert missing_token.json()["success"] is False
    assert missing_token.json()["error"]["code"] == "UNAUTHORIZED"
    assert missing_token.json()["error"]["message"] == "Authentication required"
    assert missing_token.json()["error"]["details"] is None
    assert profile.status_code == 200
    assert profile.json()["data"]["role"] == "student"
    assert "password_hash" not in profile.json()["data"]
    assert logout_response.status_code == 200
    assert logout_response.json()["data"]["logged_out"] is True
    assert session_logout_response.status_code == 200
    logout.assert_has_awaits(
        [call(str(user.id), None), call(str(user.id), "refresh-token")]
    )


def test_auth_errors_use_contract_envelopes(
    client: TestClient,
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    monkeypatch.setattr(
        service,
        "login",
        AsyncMock(
            side_effect=ApiException(
                status_code=429,
                code="RATE_LIMITED",
                message="Too many requests",
            )
        ),
    )
    rate_limited = client.post(
        "/api/v1/auth/login",
        json={"email": "student@example.com", "password": "StudentPass123"},
    )
    validation = client.post("/api/v1/auth/register", json={"email": "invalid"})
    not_found = client.get("/api/v1/auth/unknown")
    method_not_allowed = client.get("/api/v1/auth/login")

    assert validation.json().keys() == {"success", "error"}
    assert validation.json()["error"].keys() == {"code", "message", "details"}
    assert validation.status_code == 422
    assert validation.json()["success"] is False
    assert validation.json()["error"]["code"] == "VALIDATION_ERROR"
    assert validation.json()["error"]["message"] == "Request validation failed"
    assert validation.json()["error"]["details"]
    assert {"location", "message", "type"} <= validation.json()["error"]["details"][0].keys()
    assert not_found.json().keys() == {"success", "error"}
    assert not_found.json()["error"].keys() == {"code", "message", "details"}
    assert not_found.status_code == 404
    assert not_found.json()["success"] is False
    assert not_found.json()["error"]["code"] == "HTTP_404"
    assert not_found.json()["error"]["message"]
    assert not_found.json()["error"]["details"] is None
    assert method_not_allowed.json().keys() == {"success", "error"}
    assert method_not_allowed.json()["error"].keys() == {"code", "message", "details"}
    assert method_not_allowed.status_code == 405
    assert method_not_allowed.json()["success"] is False
    assert method_not_allowed.json()["error"]["code"] == "HTTP_405"
    assert method_not_allowed.json()["error"]["message"]
    assert method_not_allowed.json()["error"]["details"] is None
    assert rate_limited.status_code == 429
    assert rate_limited.json()["error"]["code"] == "RATE_LIMITED"
    assert rate_limited.json()["error"]["details"] is None
    assert rate_limited.headers["retry-after"] == "60"


def test_unhandled_auth_errors_use_contract_envelope(
    client: TestClient,
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    from fastapi.testclient import TestClient

    from app.main import app

    monkeypatch.setattr(service, "login", AsyncMock(side_effect=RuntimeError("private detail")))
    with TestClient(client.app, raise_server_exceptions=False) as safe_client:
        response = safe_client.post(
            "/api/v1/auth/login",
            json={"email": "student@example.com", "password": "StudentPass123"},
        )

    assert response.status_code == 500
    assert response.json() == {
        "success": False,
        "error": {
            "code": "INTERNAL_SERVER_ERROR",
            "message": "An unexpected error occurred",
            "details": None,
        },
    }


def test_auth_openapi_documents_error_response(client: TestClient) -> None:
    schema = client.get("/openapi.json").json()
    auth_paths = {
        "/api/v1/auth/register",
        "/api/v1/auth/login",
        "/api/v1/auth/refresh",
        "/api/v1/auth/logout",
        "/api/v1/auth/me",
    }

    assert auth_paths <= schema["paths"].keys()
    assert "/api/v1/profile" in schema["paths"]
    assert "/api/profile" not in schema["paths"]
    assert not any(path.startswith("/api/v1/identity") for path in schema["paths"])
    for path in auth_paths:
        operation = next(iter(schema["paths"][path].values()))
        assert operation["tags"] == ["Auth"]
        for status_code in ("400", "401", "403", "404", "405", "409", "422", "429"):
            response_schema = operation["responses"][status_code]["content"]["application/json"]["schema"]
            assert response_schema["$ref"].endswith("/ErrorResponse")
    assert ErrorResponse.model_json_schema()["properties"]["success"]["const"] is False


@pytest.mark.asyncio
async def test_current_user_and_role_dependency(monkeypatch: pytest.MonkeyPatch) -> None:
    user = make_user()
    token, _ = create_access_token(str(user.id), user.role.value)
    monkeypatch.setattr("app.core.deps.get_user_by_id", AsyncMock(return_value=user))

    current_user = await get_current_user(
        HTTPAuthorizationCredentials(scheme="Bearer", credentials=token)
    )
    assert current_user is user
    assert await require_role(Role.STUDENT)(current_user) is user

    with pytest.raises(ApiException) as error:
        await require_role(Role.FACULTY)(current_user)
    assert error.value.status_code == 403
    assert error.value.code == "FORBIDDEN"

    with pytest.raises(ApiException) as missing:
        await get_current_user(None)
    assert missing.value.status_code == 401
    assert missing.value.code == "UNAUTHORIZED"


def test_login_rate_limit_is_per_ip_and_email(client: TestClient, monkeypatch: pytest.MonkeyPatch) -> None:
    rate_limiter.reset()
    monkeypatch.setattr(
        service,
        "login",
        AsyncMock(
            side_effect=ApiException(
                status_code=401,
                code="INVALID_CREDENTIALS",
                message="Invalid email or password",
            )
        ),
    )
    payload = {"email": "limiter@example.com", "password": "StudentPass123"}

    for _ in range(5):
        assert client.post("/api/v1/auth/login", json=payload).status_code == 401
    limited = client.post("/api/v1/auth/login", json=payload)
    different_email = client.post(
        "/api/v1/auth/login",
        json={**payload, "email": "another-limiter@example.com"},
    )

    assert limited.status_code == 429
    assert limited.json()["success"] is False
    assert limited.json()["error"]["code"] == "RATE_LIMITED"
    assert int(limited.headers["retry-after"]) > 0
    assert different_email.status_code == 401
    rate_limiter.reset()


def test_register_rate_limit_is_per_account(client: TestClient, monkeypatch: pytest.MonkeyPatch) -> None:
    rate_limiter.reset()
    monkeypatch.setattr(
        service,
        "signup",
        AsyncMock(
            side_effect=ApiException(status_code=409, code="EMAIL_EXISTS", message="Email is already registered")
        ),
    )
    payload = {
        "email": "register-limiter@example.com",
        "password": "StudentPass123",
        "full_name": "Student User",
    }

    for _ in range(settings.REGISTER_RATE_LIMIT_PER_ACCOUNT):
        assert client.post("/api/v1/auth/register", json=payload).status_code == 409
    limited = client.post("/api/v1/auth/register", json=payload)

    assert limited.status_code == 429
    assert limited.json()["error"]["code"] == "RATE_LIMITED"
    assert int(limited.headers["retry-after"]) > 0
    rate_limiter.reset()


def test_login_rate_limit_is_also_bounded_per_ip(client: TestClient, monkeypatch: pytest.MonkeyPatch) -> None:
    rate_limiter.reset()
    monkeypatch.setattr(
        service,
        "login",
        AsyncMock(
            side_effect=ApiException(
                status_code=401,
                code="INVALID_CREDENTIALS",
                message="Invalid email or password",
            )
        ),
    )

    for index in range(settings.LOGIN_RATE_LIMIT_PER_IP):
        response = client.post(
            "/api/v1/auth/login",
            json={"email": f"ip-limit-{index}@example.com", "password": "StudentPass123"},
        )
        assert response.status_code == 401

    limited = client.post(
        "/api/v1/auth/login",
        json={"email": "ip-limit-final@example.com", "password": "StudentPass123"},
    )

    assert limited.status_code == 429
    assert limited.json()["error"]["code"] == "RATE_LIMITED"
    rate_limiter.reset()


def test_registration_per_ip_limit_is_higher_than_the_previous_default(
    client: TestClient,
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    rate_limiter.reset()
    monkeypatch.setattr(
        service,
        "signup",
        AsyncMock(
            side_effect=ApiException(status_code=409, code="EMAIL_EXISTS", message="Email is already registered")
        ),
    )

    for index in range(settings.REGISTER_RATE_LIMIT):
        response = client.post(
            "/api/v1/auth/register",
            json={
                "email": f"register-ip-limit-{index}@example.com",
                "password": "StudentPass123",
                "full_name": "Student User",
            },
        )
        assert response.status_code == 409

    limited = client.post(
        "/api/v1/auth/register",
        json={
            "email": "register-ip-limit-final@example.com",
            "password": "StudentPass123",
            "full_name": "Student User",
        },
    )

    assert limited.status_code == 429
    rate_limiter.reset()


def test_refresh_rate_limit_is_thirty_per_ip(client: TestClient, monkeypatch: pytest.MonkeyPatch) -> None:
    rate_limiter.reset()
    monkeypatch.setattr(
        service,
        "refresh",
        AsyncMock(side_effect=ApiException(status_code=401, code="INVALID_TOKEN", message="Invalid or expired token")),
    )
    payload = {"refresh_token": "not-a-real-refresh-token"}

    for _ in range(30):
        assert client.post("/api/v1/auth/refresh", json=payload).status_code == 401
    limited = client.post("/api/v1/auth/refresh", json=payload)

    assert limited.status_code == 429
    assert limited.json()["error"]["code"] == "RATE_LIMITED"
    assert int(limited.headers["retry-after"]) > 0
    rate_limiter.reset()