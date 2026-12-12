from types import SimpleNamespace
from typing import Iterator

import pytest
from fastapi.testclient import TestClient

from app.core.base_document import utc_now
from app.core.rate_limit import rate_limiter
from app.modules.identity import service
from app.modules.identity.models import RefreshToken, User
from app.modules.profile.models import Profile


@pytest.fixture
def auth_client(
    client: TestClient,
    monkeypatch: pytest.MonkeyPatch,
) -> Iterator[TestClient]:
    users_by_email: dict[str, User] = {}
    profiles_by_user_id: dict[str, Profile] = {}
    refresh_tokens_by_jti: dict[str, RefreshToken] = {}

    async def get_user_by_email(email: str) -> User | None:
        return users_by_email.get(email)

    async def get_user_by_id(user_id: str) -> User | None:
        return next((user for user in users_by_email.values() if str(user.id) == user_id), None)

    async def create_user_with_profile(
        user: User,
        profile: Profile,
        refresh_token: RefreshToken | None = None,
    ) -> User:
        users_by_email[user.email] = user
        profiles_by_user_id[str(profile.id)] = profile
        if refresh_token is not None:
            refresh_tokens_by_jti[refresh_token.jti] = refresh_token
        return user

    async def get_profile_by_user_id(user_id: object) -> Profile | None:
        return profiles_by_user_id.get(str(user_id))

    async def update_last_login(user_id: str, last_login_at: object) -> None:
        user = next(user for user in users_by_email.values() if str(user.id) == str(user_id))
        user.last_login_at = last_login_at

    async def update_profile(
        user_id: object,
        set_values: dict[str, object],
        skills_add: list[str],
        skills_remove: list[str],
    ) -> Profile | None:
        profile = profiles_by_user_id.get(str(user_id))
        if profile is None:
            return None
        updated_skills = [skill for skill in profile.skills if skill not in skills_remove]
        for skill in skills_add:
            if skill not in updated_skills:
                updated_skills.append(skill)
        if len(updated_skills) > 50:
            return None
        for field, value in set_values.items():
            setattr(profile, field, value)
        profile.skills = updated_skills
        profile.updated_at = utc_now()
        return profile

    async def save_refresh_token(token: RefreshToken) -> RefreshToken:
        refresh_tokens_by_jti[token.jti] = token
        return token

    async def get_refresh_token(jti: str) -> RefreshToken | None:
        return refresh_tokens_by_jti.get(jti)

    async def revoke_refresh_token(token: RefreshToken, *, rotated: bool = False) -> bool:
        if token.revoked:
            return False
        token.revoked = True
        token.revoked_at = utc_now()
        token.rotated_at = token.revoked_at if rotated else None
        return True

    async def revoke_all_for_user(user_id: str) -> None:
        user = next((user for user in users_by_email.values() if str(user.id) == user_id), None)
        if user is not None:
            user.token_version += 1
        for token in refresh_tokens_by_jti.values():
            if token.user_id == user_id:
                token.revoked = True
                token.revoked_at = utc_now()
                token.rotated_at = None

    async def delete_account(user_id: str) -> bool:
        user = next((user for user in users_by_email.values() if str(user.id) == user_id), None)
        if user is None:
            return False
        users_by_email.pop(user.email, None)
        profiles_by_user_id.pop(user_id, None)
        for jti, token in list(refresh_tokens_by_jti.items()):
            if token.user_id == user_id:
                refresh_tokens_by_jti.pop(jti, None)
        return True

    for document in (User, Profile, RefreshToken):
        monkeypatch.setattr(
            document,
            "get_settings",
            classmethod(lambda cls: SimpleNamespace(motor_collection=object())),
        )
    monkeypatch.setattr(service.repository, "get_user_by_email", get_user_by_email)
    monkeypatch.setattr(service.repository, "get_user_by_id", get_user_by_id)
    monkeypatch.setattr(service.repository, "create_user_with_profile", create_user_with_profile)
    monkeypatch.setattr(service.repository, "get_profile_by_user_id", get_profile_by_user_id)
    monkeypatch.setattr(service.repository, "update_last_login", update_last_login)
    monkeypatch.setattr(service.repository, "update_profile", update_profile)
    monkeypatch.setattr(service.repository, "save_refresh_token", save_refresh_token)
    monkeypatch.setattr(service.repository, "get_refresh_token", get_refresh_token)
    monkeypatch.setattr(service.repository, "revoke_refresh_token", revoke_refresh_token)
    monkeypatch.setattr(service.repository, "revoke_all_for_user", revoke_all_for_user)
    monkeypatch.setattr(service.repository, "delete_account", delete_account, raising=False)
    monkeypatch.setattr(service, "record_event", _async_noop)
    rate_limiter.reset()
    try:
        yield client
    finally:
        rate_limiter.reset()


async def _async_noop(*args: object, **kwargs: object) -> None:
    return None


def assert_success_envelope(response, status_code: int) -> dict:
    assert response.status_code == status_code
    body = response.json()
    assert set(body) == {"success", "message", "data"}
    assert body["success"] is True
    assert body["message"] is None
    assert isinstance(body["data"], dict)
    return body["data"]


def assert_error_envelope(
    response,
    status_code: int,
    code: str,
    message: str,
) -> dict:
    assert response.status_code == status_code
    body = response.json()
    assert set(body) == {"success", "error"}
    assert body["success"] is False
    assert set(body["error"]) == {"code", "message", "details"}
    assert body["error"]["code"] == code
    assert body["error"]["message"] == message
    return body["error"]


def test_auth_route_contract_lifecycle(auth_client: TestClient) -> None:
    email = "route-contract@example.com"
    password = "StrongPass123"
    registration = auth_client.post(
        "/api/v1/auth/register",
        json={"email": email, "password": password, "full_name": "Route Contract"},
    )
    registered = assert_success_envelope(registration, 201)
    assert set(registered) == {"access_token", "refresh_token", "token_type", "expires_in", "user"}
    assert registered["token_type"] == "bearer"
    assert registered["expires_in"] > 0
    assert set(registered["user"]) == {"id", "email", "full_name", "role", "created_at"}
    assert registered["user"]["email"] == email

    retried_registration = auth_client.post(
        "/api/v1/auth/register",
        json={"email": email, "password": password, "full_name": "Route Contract"},
    )
    retried = assert_success_envelope(retried_registration, 201)
    assert retried["user"]["id"] == registered["user"]["id"]

    duplicate_with_wrong_password = auth_client.post(
        "/api/v1/auth/register",
        json={"email": email, "password": "WrongPass123", "full_name": "Route Contract"},
    )
    assert_error_envelope(
        duplicate_with_wrong_password,
        409,
        "EMAIL_EXISTS",
        "Email is already registered",
    )

    weak_password = auth_client.post(
        "/api/v1/auth/register",
        json={"email": "weak-password@example.com", "password": "weakpassword", "full_name": "Weak User"},
    )
    validation_error = assert_error_envelope(
        weak_password,
        422,
        "VALIDATION_ERROR",
        "Request validation failed",
    )
    assert len(validation_error["details"]) == 1
    assert set(validation_error["details"][0]) == {"location", "message", "type"}
    assert validation_error["details"][0]["location"] == ["body", "password"]
    assert "Password must contain at least one number" in validation_error["details"][0]["message"]

    login = auth_client.post(
        "/api/v1/auth/login",
        json={"email": email, "password": password},
    )
    logged_in = assert_success_envelope(login, 200)
    assert set(logged_in) == set(registered)
    assert logged_in["user"] == registered["user"]

    invalid_login = auth_client.post(
        "/api/v1/auth/login",
        json={"email": email, "password": "WrongPass123"},
    )
    assert_error_envelope(
        invalid_login,
        401,
        "INVALID_CREDENTIALS",
        "Invalid email or password",
    )

    profile = auth_client.get(
        "/api/v1/auth/me",
        headers={"Authorization": f"Bearer {logged_in['access_token']}"},
    )
    profile_data = assert_success_envelope(profile, 200)
    assert profile_data == registered["user"]
    missing_auth = auth_client.get("/api/v1/auth/me")
    assert_error_envelope(missing_auth, 401, "UNAUTHORIZED", "Authentication required")

    rotated = auth_client.post(
        "/api/v1/auth/refresh",
        json={"refresh_token": logged_in["refresh_token"]},
    )
    rotated_data = assert_success_envelope(rotated, 200)
    assert set(rotated_data) == set(registered)
    assert rotated_data["refresh_token"] != logged_in["refresh_token"]

    replayed = auth_client.post(
        "/api/v1/auth/refresh",
        json={"refresh_token": logged_in["refresh_token"]},
    )
    replayed_data = assert_success_envelope(replayed, 200)
    assert set(replayed_data) == set(registered)
    assert replayed_data["refresh_token"] != logged_in["refresh_token"]

    single_logout = auth_client.post(
        "/api/v1/auth/logout",
        headers={"Authorization": f"Bearer {logged_in['access_token']}"},
        json={"refresh_token": rotated_data["refresh_token"]},
    )
    assert assert_success_envelope(single_logout, 200) == {"logged_out": True}

    independent_session = auth_client.post(
        "/api/v1/auth/refresh",
        json={"refresh_token": registered["refresh_token"]},
    )
    independent_data = assert_success_envelope(independent_session, 200)

    all_logout = auth_client.post(
        "/api/v1/auth/logout",
        headers={"Authorization": f"Bearer {registered['access_token']}"},
    )
    assert assert_success_envelope(all_logout, 200) == {"logged_out": True}

    revoked_session = auth_client.post(
        "/api/v1/auth/refresh",
        json={"refresh_token": independent_data["refresh_token"]},
    )
    assert_error_envelope(revoked_session, 401, "INVALID_TOKEN", "Invalid or expired token")

    for access_token in (registered["access_token"], logged_in["access_token"], independent_data["access_token"]):
        assert_error_envelope(
            auth_client.get("/api/v1/auth/me", headers={"Authorization": f"Bearer {access_token}"}),
            401,
            "INVALID_TOKEN",
            "Invalid or expired token",
        )

    fresh_login = assert_success_envelope(
        auth_client.post("/api/v1/auth/login", json={"email": email, "password": password}),
        200,
    )
    assert_success_envelope(
        auth_client.get("/api/v1/auth/me", headers={"Authorization": f"Bearer {fresh_login['access_token']}"}),
        200,
    )


def test_refresh_reuse_detection_invalidates_outstanding_access_tokens(auth_client: TestClient) -> None:
    registered = assert_success_envelope(
        auth_client.post(
            "/api/v1/auth/register",
            json={"email": "reuse@example.com", "password": "StrongPass123", "full_name": "Reuse Victim"},
        ),
        201,
    )
    stolen_refresh_token = registered["refresh_token"]
    rotated = assert_success_envelope(
        auth_client.post("/api/v1/auth/refresh", json={"refresh_token": stolen_refresh_token}),
        200,
    )
    stolen_jti = service.decode_token(stolen_refresh_token, "refresh")["jti"]
    stored = auth_client.portal.call(service.repository.get_refresh_token, stolen_jti)
    stored.rotated_at = None  # Simulate a replay after the rotation grace window.

    assert_error_envelope(
        auth_client.post("/api/v1/auth/refresh", json={"refresh_token": stolen_refresh_token}),
        401,
        "INVALID_TOKEN",
        "Invalid or expired token",
    )
    assert_error_envelope(
        auth_client.get("/api/v1/auth/me", headers={"Authorization": f"Bearer {rotated['access_token']}"}),
        401,
        "INVALID_TOKEN",
        "Invalid or expired token",
    )


def test_auth_requests_reject_oversized_credentials(auth_client: TestClient) -> None:
    oversized_login = auth_client.post(
        "/api/v1/auth/login",
        json={"email": "big@example.com", "password": "x" * 100_000},
    )
    error = assert_error_envelope(oversized_login, 422, "VALIDATION_ERROR", "Request validation failed")
    assert error["details"][0]["location"] == ["body", "password"]

    oversized_refresh = auth_client.post("/api/v1/auth/refresh", json={"refresh_token": "x" * 100_000})
    assert_error_envelope(oversized_refresh, 422, "VALIDATION_ERROR", "Request validation failed")


def test_delete_account_removes_authenticated_user_and_prevents_reuse(auth_client: TestClient) -> None:
    registration = auth_client.post(
        "/api/v1/auth/register",
        json={"email": "delete-me@example.com", "password": "StrongPass123", "full_name": "Delete Me"},
    )
    registered = assert_success_envelope(registration, 201)
    headers = {"Authorization": f"Bearer {registered['access_token']}"}

    deleted = auth_client.delete("/api/v1/auth/me", headers=headers)

    assert assert_success_envelope(deleted, 200) == {"deleted": True}
    assert_error_envelope(
        auth_client.get("/api/v1/auth/me", headers=headers),
        401,
        "UNAUTHORIZED",
        "User account was not found",
    )
    assert_error_envelope(
        auth_client.post(
            "/api/v1/auth/login",
            json={"email": "delete-me@example.com", "password": "StrongPass123"},
        ),
        401,
        "INVALID_CREDENTIALS",
        "Invalid email or password",
    )

    revoked_session = auth_client.post(
        "/api/v1/auth/refresh",
        json={"refresh_token": registered["refresh_token"]},
    )
    assert_error_envelope(revoked_session, 401, "INVALID_TOKEN", "Invalid or expired token")


def test_profile_api_uses_field_patches_and_content_etags(auth_client: TestClient) -> None:
    registration = auth_client.post(
        "/api/v1/auth/register",
        json={
            "email": "profile-v2@example.com",
            "password": "StrongPass123",
            "full_name": "Profile V2",
        },
    )
    registered = assert_success_envelope(registration, 201)
    headers = {"Authorization": f"Bearer {registered['access_token']}"}

    initial_profile = auth_client.get("/api/v1/profile", headers=headers)
    initial_data = assert_success_envelope(initial_profile, 200)
    assert "metadata" not in initial_data
    assert "version" not in initial_data
    assert initial_data["fullName"] == "Profile V2"
    assert initial_data["bio"] is None
    assert initial_data["skills"] == []
    etag = initial_profile.headers["etag"]
    assert etag.startswith('"') and etag.endswith('"')
    assert len(etag.strip('"')) == 64

    not_modified = auth_client.get(
        "/api/v1/profile",
        headers={**headers, "If-None-Match": etag},
    )
    assert not_modified.status_code == 304
    assert not_modified.headers["etag"] == etag

    updated = auth_client.patch(
        "/api/v1/profile",
        headers=headers,
        json={
            "set": {
                "bio": "Backend developer",
                "phone": None,
                "college": "Integration University",
                "branch": "Artificial Intelligence",
                "yearOfStudy": "Semester 3",
                "degree": "B.Tech",
                "graduationYear": "2027",
            },
            "skills": {"add": ["Python"], "remove": []},
        },
    )
    updated_data = assert_success_envelope(updated, 200)
    assert updated_data["bio"] == "Backend developer"
    assert updated_data["phone"] is None
    assert updated_data["college"] == "Integration University"
    assert updated_data["branch"] == "Artificial Intelligence"
    assert updated_data["yearOfStudy"] == "Semester 3"
    assert updated_data["degree"] == "B.Tech"
    assert updated_data["graduationYear"] == "2027"
    assert updated_data["skills"] == ["Python"]
    assert updated.headers["etag"] != etag


def test_profile_routes_require_auth_and_reject_legacy_path(auth_client: TestClient) -> None:
    unauthorized = auth_client.get("/api/v1/profile")
    assert_error_envelope(unauthorized, 401, "UNAUTHORIZED", "Authentication required")
    assert auth_client.get("/api/profile").status_code == 404


@pytest.mark.parametrize(
    "payload",
    [
        {"set": {"unknownField": "value"}},
        {"set": {"email": "changed@example.com"}},
        {"set": {"resumeFileName": "resume.pdf"}},
        {"set": {"isResumeVerified": False}},
        {"set": {"bio": "x" * 2001}},
        {"set": {"graduationYear": "June 2027"}},
        {"set": {"linkedinUrl": "not-a-url"}},
        {"set": {"fullName": None}},
        {"set": {"fullName": "   "}},
        {"skills": {"add": [f"skill-{index}" for index in range(51)]}},
    ],
)
def test_profile_patch_rejects_unknown_or_invalid_fields(
    auth_client: TestClient,
    payload: dict[str, object],
) -> None:
    registration = auth_client.post(
        "/api/v1/auth/register",
        json={"email": "profile-validation@example.com", "password": "StrongPass123", "full_name": "Profile"},
    )
    registered = assert_success_envelope(registration, 201)

    response = auth_client.patch(
        "/api/v1/profile",
        headers={"Authorization": f"Bearer {registered['access_token']}"},
        json=payload,
    )

    assert response.status_code == 422
    assert response.json()["error"]["details"]


def test_profile_skills_limit_rejects_overflow_without_partial_update(auth_client: TestClient) -> None:
    registration = auth_client.post(
        "/api/v1/auth/register",
        json={"email": "profile-skills@example.com", "password": "StrongPass123", "full_name": "Profile"},
    )
    registered = assert_success_envelope(registration, 201)
    headers = {"Authorization": f"Bearer {registered['access_token']}"}
    first_update = auth_client.patch(
        "/api/v1/profile",
        headers=headers,
        json={"skills": {"add": [f"skill-{index}" for index in range(50)]}},
    )
    assert first_update.status_code == 200

    overflow = auth_client.patch(
        "/api/v1/profile",
        headers=headers,
        json={"set": {"bio": "must not be applied"}, "skills": {"add": ["skill-50"]}},
    )
    assert overflow.status_code == 422
    profile = assert_success_envelope(auth_client.get("/api/v1/profile", headers=headers), 200)
    assert len(profile["skills"]) == 50
    assert profile["bio"] is None