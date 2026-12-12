import os
import time
from collections.abc import AsyncIterator

from bson import BSON
import pytest
import pytest_asyncio
from httpx import ASGITransport, AsyncClient

from app.core import database
from app.core.config import settings
from app.main import app
from app.modules.identity import repository

pytestmark = pytest.mark.skipif(
    os.environ.get("RUN_INTEGRATION") != "1",
    reason="Set RUN_INTEGRATION=1 to run tests against MongoDB",
)


@pytest_asyncio.fixture
async def integration_client() -> AsyncIterator[tuple[AsyncClient, set[str]]]:
    if settings.DB_NAME != "skillpilot_test":
        pytest.fail("Integration tests require DB_NAME=skillpilot_test; refusing to connect")

    created_emails: set[str] = set()
    try:
        await database.init_db()
        async with AsyncClient(
            transport=ASGITransport(app=app),
            base_url="http://testserver",
        ) as client:
            yield client, created_emails
    finally:
        db = database.database
        if db is not None:
            for email in created_emails:
                user = await db["users"].find_one({"email": email}, {"_id": 1})
                if user is None:
                    continue
                user_id = str(user["_id"])
                await db["refresh_tokens"].delete_many({"user_id": user_id})
                await db["audit_events"].delete_many({"user_id": user_id})
                await db["profiles"].delete_one({"_id": user["_id"]})
                await db["users"].delete_one({"_id": user["_id"]})
        await database.close_db()


@pytest.mark.asyncio
async def test_auth_round_trip_persists_only_in_test_database(
    integration_client: tuple[AsyncClient, set[str]],
) -> None:
    client, created_emails = integration_client
    email = f"integration-{time.time_ns()}@example.com"
    password = "IntegrationPass123"
    created_emails.add(email)

    registration = await client.post(
        "/api/v1/auth/register",
        json={"email": email, "password": password, "full_name": "Integration Test"},
    )
    assert registration.status_code == 201
    assert registration.json()["success"] is True
    user_id = registration.json()["data"]["user"]["id"]
    stored_user = await database.database["users"].find_one({"email": email})
    assert stored_user is not None
    assert not {"full_name", "metadata", "profile_version", "profile_update_operations"}.intersection(stored_user)
    stored_profile = await database.database["profiles"].find_one({"_id": stored_user["_id"]})
    assert stored_profile["full_name"] == "Integration Test"
    assert stored_profile["skills"] == []
    assert await database.database["refresh_tokens"].count_documents({"user_id": user_id}) == 1

    login = await client.post(
        "/api/v1/auth/login",
        json={"email": email, "password": password},
    )
    assert login.status_code == 200
    assert login.json()["success"] is True

    profile = await client.get(
        "/api/v1/auth/me",
        headers={"Authorization": f"Bearer {login.json()['data']['access_token']}"},
    )
    assert profile.status_code == 200
    assert profile.json()["data"]["email"] == email

    profile_update = await client.patch(
        "/api/v1/profile",
        headers={"Authorization": f"Bearer {login.json()['data']['access_token']}"},
        json={
            "set": {
                "college": "Integration University",
                "branch": "Artificial Intelligence",
                "yearOfStudy": "Semester 4",
                "degree": "B.Tech",
                "graduationYear": "2027",
                "bio": "Backend developer",
                "phone": "+1 555 0100",
                "linkedinUrl": "https://linkedin.com/in/integration",
                "githubUrl": "https://github.com/integration",
                "portfolioUrl": "https://integration.dev",
            },
            "skills": {"add": ["Python", "FastAPI"]},
        },
    )
    assert profile_update.status_code == 200
    assert profile_update.json()["data"]["skills"] == ["Python", "FastAPI"]
    stored_profile = await database.database["profiles"].find_one({"_id": stored_user["_id"]})
    assert stored_profile["bio"] == "Backend developer"
    assert stored_profile["college"] == "Integration University"
    assert stored_profile["branch"] == "Artificial Intelligence"
    assert stored_profile["year_of_study"] == "Semester 4"
    assert stored_profile["degree"] == "B.Tech"
    assert stored_profile["graduation_year"] == "2027"
    assert stored_profile["skills"] == ["Python", "FastAPI"]

    reordered_update = await client.patch(
        "/api/v1/profile",
        headers={"Authorization": f"Bearer {login.json()['data']['access_token']}"},
        json={"skills": {"add": ["Docker", "FastAPI", "Docker"], "remove": ["Python"]}},
    )
    assert reordered_update.status_code == 200
    assert reordered_update.json()["data"]["skills"] == ["FastAPI", "Docker"]

    stored_user = await database.database["users"].find_one({"_id": stored_user["_id"]})
    user_size_before_updates = len(BSON.encode(stored_user))
    for index in range(1000):
        await repository.update_profile(stored_user["_id"], {"bio": f"update-{index}"}, [], [])
    user_after_updates = await database.database["users"].find_one({"_id": stored_user["_id"]})
    assert len(BSON.encode(user_after_updates)) == user_size_before_updates