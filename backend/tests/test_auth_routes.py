from types import SimpleNamespace
from typing import Iterator

import pytest
from fastapi.testclient import TestClient

from app.core.base_document import utc_now
from app.core.rate_limit import rate_limiter
from app.modules.identity import service
from app.modules.identity.models import RefreshToken, User


@pytest.fixture
def auth_client(
    client: TestClient,
    monkeypatch: pytest.MonkeyPatch,
) -> Iterator[TestClient]:
    users_by_email: dict[str, User] = {}
    refresh_tokens_by_jti: dict[str, RefreshToken] = {}

    async def get_user_by_email(email: str) -> User | None:
        return users_by_email.get(email)

    async def get_user_by_id(user_id: str) -> User | None:
        return next((user for user in users_by_email.values() if str(user.id) == user_id), None)

    async def create_user(user: User) -> User:
        users_by_email[user.email] = user
        return user

    async def save_user(user: User) -> User:
        users_by_email[user.email] = user
        return user

    async def save_refresh_token(token: RefreshToken) -> RefreshToken:
        refresh_tokens_by_jti[token.jti] = token
        return token

    async def get_refresh_token(jti: str) -> RefreshToken | None:
        return refresh_tokens_by_jti.get(jti)

    async def revoke_refresh_token(token: RefreshToken) -> bool:
        if token.revoked:
            return False
        token.revoked = True
        token.revoked_at = utc_now()
        return True

    async def revoke_all_for_user(user_id: str) -> None:
        for token in refresh_tokens_by_jti.values():
            if token.user_id == user_id and not token.revoked:
                token.revoked = True
                token.revoked_at = utc_now()

    for document in (User, RefreshToken):
        monkeypatch.setattr(
            document,
            "get_settings",
            classmethod(lambda cls: SimpleNamespace(motor_collection=object())),
        )
    monkeypatch.setattr(service.repository, "get_user_by_email", get_user_by_email)
    monkeypatch.setattr(service.repository, "get_user_by_id", get_user_by_id)
    monkeypatch.setattr(service.repository, "create_user", create_user)
    monkeypatch.setattr(service.repository, "save_user", save_user)
    monkeypatch.setattr(service.repository, "save_refresh_token", save_refresh_token)
    monkeypatch.setattr(service.repository, "get_refresh_token", get_refresh_token)
    monkeypatch.setattr(service.repository, "revoke_refresh_token", revoke_refresh_token)
    monkeypatch.setattr(service.repository, "revoke_all_for_user", revoke_all_for_user)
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

    duplicate = auth_client.post(
        "/api/v1/auth/register",
        json={"email": email, "password": password, "full_name": "Route Contract"},
    )
    assert_error_envelope(duplicate, 409, "EMAIL_EXISTS", "Email is already registered")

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
    assert_error_envelope(replayed, 401, "INVALID_TOKEN", "Invalid or expired token")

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


def test_profile_routes_require_auth_and_round_trip_metadata(auth_client: TestClient) -> None:
    registration = auth_client.post(
        "/api/v1/auth/register",
        json={
            "email": "profile-contract@example.com",
            "password": "StrongPass123",
            "full_name": "Profile Contract",
        },
    )
    registered = assert_success_envelope(registration, 201)
    headers = {"Authorization": f"Bearer {registered['access_token']}"}

    unauthorized = auth_client.get("/api/profile")
    assert_error_envelope(unauthorized, 401, "UNAUTHORIZED", "Authentication required")

    initial_profile = auth_client.get("/api/profile", headers=headers)
    initial_data = assert_success_envelope(initial_profile, 200)
    assert set(initial_data) == {"id", "fullName", "email", "metadata"}
    assert initial_data["fullName"] == "Profile Contract"
    assert initial_data["metadata"] == {
        "bio": None,
        "phone": None,
        "linkedinUrl": None,
        "githubUrl": None,
        "portfolioUrl": None,
        "skills": [],
        "college": None,
        "branch": None,
        "yearOfStudy": None,
        "cgpa": None,
        "targetRole": None,
        "resumeFileName": None,
        "resumeUploadedDate": None,
        "isResumeVerified": None,
    }

    updated_profile = auth_client.patch(
        "/api/profile",
        headers=headers,
        json={
            "metadata": {
                "college": "Indian Institute of Technology",
                "branch": "Artificial Intelligence & ML",
                "yearOfStudy": "Semester 4",
                "isResumeVerified": False,
                "bio": "Passionate AI/ML engineer building intelligent systems.",
                "phone": "+91 9876543210",
                "linkedinUrl": "https://linkedin.com/in/abhayraj",
                "githubUrl": "https://github.com/abhayraj",
                "portfolioUrl": "https://abhayraj.dev",
                "skills": ["Python", "PyTorch", "Kotlin", "Jetpack Compose"],
            }
        },
    )
    updated_data = assert_success_envelope(updated_profile, 200)
    assert updated_data["metadata"]["college"] == "Indian Institute of Technology"
    assert updated_data["metadata"]["yearOfStudy"] == "Semester 4"
    assert updated_data["metadata"]["isResumeVerified"] is False
    assert updated_data["metadata"]["bio"] == "Passionate AI/ML engineer building intelligent systems."
    assert updated_data["metadata"]["phone"] == "+91 9876543210"
    assert updated_data["metadata"]["linkedinUrl"] == "https://linkedin.com/in/abhayraj"
    assert updated_data["metadata"]["githubUrl"] == "https://github.com/abhayraj"
    assert updated_data["metadata"]["portfolioUrl"] == "https://abhayraj.dev"
    assert updated_data["metadata"]["skills"] == ["Python", "PyTorch", "Kotlin", "Jetpack Compose"]

    partial_update = auth_client.patch(
        "/api/v1/profile",
        headers=headers,
        json={"metadata": {"cgpa": "8.8 / 10.0", "targetRole": "ML Engineer"}},
    )
    partial_data = assert_success_envelope(partial_update, 200)
    assert partial_data["metadata"]["college"] == "Indian Institute of Technology"
    assert partial_data["metadata"]["cgpa"] == "8.8 / 10.0"
    assert partial_data["metadata"]["targetRole"] == "ML Engineer"
    assert partial_data["metadata"]["isResumeVerified"] is False
    assert partial_data["metadata"]["bio"] == "Passionate AI/ML engineer building intelligent systems."
    assert partial_data["metadata"]["skills"] == ["Python", "PyTorch", "Kotlin", "Jetpack Compose"]

    fetched_versioned_profile = auth_client.get("/api/v1/profile", headers=headers)
    assert assert_success_envelope(fetched_versioned_profile, 200) == partial_data