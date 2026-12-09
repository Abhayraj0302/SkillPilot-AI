import os
import time
from collections.abc import AsyncIterator

import pytest
import pytest_asyncio
from httpx import ASGITransport, AsyncClient

from app.core import database
from app.core.config import settings
from app.main import app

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
    assert await database.database["users"].find_one({"email": email}) is not None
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
            "metadata": {
                "college": "Integration University",
                "yearOfStudy": "Semester 4",
                "bio": "Backend developer",
                "phone": "+1 555 0100",
                "linkedinUrl": "https://linkedin.com/in/integration",
                "githubUrl": "https://github.com/integration",
                "portfolioUrl": "https://integration.dev",
                "skills": ["Python", "FastAPI"],
            }
        },
    )
    assert profile_update.status_code == 200
    stored_user = await database.database["users"].find_one({"email": email})
    assert stored_user["metadata"] == {
        "bio": "Backend developer",
        "phone": "+1 555 0100",
        "linkedin_url": "https://linkedin.com/in/integration",
        "github_url": "https://github.com/integration",
        "portfolio_url": "https://integration.dev",
        "skills": ["Python", "FastAPI"],
        "college": "Integration University",
        "branch": None,
        "year_of_study": "Semester 4",
        "cgpa": None,
        "target_role": None,
        "resume_file_name": None,
        "resume_uploaded_date": None,
        "is_resume_verified": None,
    }