from collections.abc import AsyncIterator
from typing import Any

from bson import ObjectId
import pytest

from scripts.migrate_profiles import migrate_profiles


class FakeCursor:
    def __init__(self, documents: list[dict[str, Any]]) -> None:
        self.documents = documents

    def batch_size(self, batch_size: int) -> "FakeCursor":
        return self

    async def to_list(self, length: int) -> list[dict[str, Any]]:
        return self.documents[:length]

    def __aiter__(self) -> AsyncIterator[dict[str, Any]]:
        return self._iterate()

    async def _iterate(self) -> AsyncIterator[dict[str, Any]]:
        for document in self.documents:
            yield document


class FakeCollection:
    def __init__(self, documents: list[dict[str, Any]]) -> None:
        self.documents = documents

    def find(
        self,
        query: dict[str, Any] | None = None,
        projection: dict[str, int] | None = None,
    ) -> FakeCursor:
        query = query or {}
        identifiers = query.get("_id", {}).get("$in")
        documents = [
            document
            for document in self.documents
            if identifiers is None or document["_id"] in identifiers
        ]
        if projection is not None:
            documents = [
                {field: document[field] for field, include in projection.items() if include and field in document}
                for document in documents
            ]
        return FakeCursor(documents)

    async def count_documents(self, query: dict[str, Any]) -> int:
        identifiers = query.get("_id", {}).get("$in")
        if identifiers is None:
            return len(self.documents)
        return sum(document["_id"] in identifiers for document in self.documents)

    async def bulk_write(self, operations: list[Any], ordered: bool) -> None:
        for operation in operations:
            identifier = operation._filter["_id"]
            document = next(
                (item for item in self.documents if item["_id"] == identifier),
                None,
            )
            if "$setOnInsert" in operation._doc and document is None:
                self.documents.append(dict(operation._doc["$setOnInsert"]))
            elif "$unset" in operation._doc and document is not None:
                for field in operation._doc["$unset"]:
                    document.pop(field, None)


class FakeDatabase:
    def __init__(self, users: list[dict[str, Any]], profiles: list[dict[str, Any]] | None = None) -> None:
        self.collections = {
            "users": FakeCollection(users),
            "profiles": FakeCollection(profiles or []),
        }

    def __getitem__(self, name: str) -> FakeCollection:
        return self.collections[name]


def seeded_database() -> tuple[FakeDatabase, ObjectId]:
    user_id = ObjectId()
    database = FakeDatabase(
        [
            {
                "_id": user_id,
                "email": "student@example.com",
                "full_name": "Student User",
                "password_hash": "hashed-password",
                "metadata": {
                    "bio": "Backend developer",
                    "phone": "+1 555 0100",
                    "linkedin_url": "https://linkedin.com/in/student",
                    "github_url": "https://github.com/student",
                    "portfolio_url": "https://student.dev",
                    "skills": ["Python", "FastAPI"],
                    "college": "Test University",
                    "branch": "Computer Science",
                    "year_of_study": "Year 3",
                    "degree": "B.Sc.",
                    "graduation_year": "2027",
                    "cgpa": "8.8",
                    "target_role": "Backend Engineer",
                    "resume_file_name": "resume.pdf",
                    "is_resume_verified": True,
                },
                "profile_version": 3,
                "profile_update_operations": [{"operation_id": "old-operation"}],
            }
        ]
    )
    return database, user_id


@pytest.mark.asyncio
async def test_migration_dry_run_does_not_write_or_clean_contract() -> None:
    database, user_id = seeded_database()
    user_before = dict(database["users"].documents[0])

    result = await migrate_profiles(database, batch_size=1, dry_run=True, contract=True)

    assert result["source_users"] == 1
    assert result["processed_users"] == 1
    assert result["verified_profiles"] == 0
    assert result["contract_cleanup_users"] == 0
    assert database["profiles"].documents == []
    assert database["users"].documents[0] == user_before
    assert user_before["_id"] == user_id


@pytest.mark.asyncio
async def test_migration_is_idempotent_and_contract_cleanup_is_explicit() -> None:
    database, user_id = seeded_database()

    first_run = await migrate_profiles(database, batch_size=1)
    profile = database["profiles"].documents[0]
    assert first_run["verified_profiles"] == 1
    assert profile["_id"] == user_id
    assert profile["full_name"] == "Student User"
    assert profile["bio"] == "Backend developer"
    assert profile["skills"] == ["Python", "FastAPI"]
    assert "resume_file_name" not in profile
    assert "is_resume_verified" not in profile

    second_run = await migrate_profiles(database, batch_size=1)
    assert second_run["existing_profiles"] == 1
    assert database["profiles"].documents == [profile]
    assert "metadata" in database["users"].documents[0]

    cleanup_run = await migrate_profiles(database, batch_size=1, contract=True)
    assert cleanup_run["contract_cleanup_users"] == 1
    assert not {
        "metadata",
        "full_name",
        "profile_version",
        "profile_update_operations",
    }.intersection(database["users"].documents[0])

    repeated_cleanup = await migrate_profiles(database, batch_size=1, contract=True)
    assert repeated_cleanup["verified_profiles"] == 1
    assert database["profiles"].documents == [profile]


@pytest.mark.asyncio
async def test_migration_rejects_profile_data_outside_new_limits_without_cleanup() -> None:
    database, _ = seeded_database()
    database["users"].documents[0]["metadata"]["skills"] = [f"skill-{index}" for index in range(51)]

    with pytest.raises(ValueError, match="new profile constraints"):
        await migrate_profiles(database, batch_size=1, contract=True)

    assert database["profiles"].documents == []
    assert "metadata" in database["users"].documents[0]