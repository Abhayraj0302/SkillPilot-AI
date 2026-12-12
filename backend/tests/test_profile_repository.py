from datetime import datetime, timezone
from types import SimpleNamespace
from unittest.mock import AsyncMock, Mock

from beanie import PydanticObjectId
from bson import BSON
import pytest

from app.core import database
from app.modules.identity import repository
from app.modules.identity.models import RefreshToken, User
from app.modules.profile.models import Profile


class AsyncContextManager:
    def __init__(self, value: object = None) -> None:
        self.value = value

    async def __aenter__(self) -> object:
        return self.value

    async def __aexit__(self, exc_type: object, exc: object, traceback: object) -> bool:
        return False


def configure_session(monkeypatch: pytest.MonkeyPatch) -> tuple[object, object]:
    session = SimpleNamespace(start_transaction=Mock(return_value=AsyncContextManager()))
    client = SimpleNamespace(start_session=AsyncMock(return_value=AsyncContextManager(session)))
    monkeypatch.setattr(database, "client", client)
    return client, session


@pytest.mark.asyncio
async def test_create_user_with_profile_and_refresh_token_share_transaction(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    user_id = PydanticObjectId()
    user = User.model_construct(
        id=user_id,
        email="student@example.com",
        password_hash="hashed-password",
    )
    profile = Profile.model_construct(id=user.id, full_name="Student User")
    refresh_token = RefreshToken.model_construct(
        user_id=str(user.id),
        jti="refresh-jti",
        token_hash="hashed-token",
        expires_at=datetime.now(timezone.utc),
    )
    user_insert = AsyncMock()
    profile_insert = AsyncMock()
    token_insert = AsyncMock()
    client, session = configure_session(monkeypatch)

    async def insert_user(document: User, *, session: object) -> User:
        await user_insert(document, session=session)
        return document

    async def insert_profile(document: Profile, *, session: object) -> Profile:
        await profile_insert(document, session=session)
        return document

    async def insert_refresh_token(document: RefreshToken, *, session: object) -> RefreshToken:
        await token_insert(document, session=session)
        return document

    monkeypatch.setattr(User, "insert", insert_user)
    monkeypatch.setattr(Profile, "insert", insert_profile)
    monkeypatch.setattr(RefreshToken, "insert", insert_refresh_token)

    result = await repository.create_user_with_profile(user, profile, refresh_token)

    assert result is user
    client.start_session.assert_awaited_once()
    session.start_transaction.assert_called_once()
    assert user_insert.await_args.kwargs["session"] is session
    assert profile_insert.await_args.kwargs["session"] is session
    assert token_insert.await_args.kwargs["session"] is session


@pytest.mark.asyncio
async def test_delete_account_removes_user_profile_and_tokens_in_one_transaction(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    user_id = PydanticObjectId()
    user_collection = SimpleNamespace(delete_one=AsyncMock(return_value=SimpleNamespace(deleted_count=1)))
    profile_collection = SimpleNamespace(delete_one=AsyncMock())
    token_collection = SimpleNamespace(delete_many=AsyncMock())
    monkeypatch.setattr(User, "get_motor_collection", classmethod(lambda cls: user_collection))
    monkeypatch.setattr(Profile, "get_motor_collection", classmethod(lambda cls: profile_collection))
    monkeypatch.setattr(RefreshToken, "get_motor_collection", classmethod(lambda cls: token_collection))
    _, session = configure_session(monkeypatch)

    assert await repository.delete_account(str(user_id)) is True

    user_collection.delete_one.assert_awaited_once_with({"_id": user_id}, session=session)
    profile_collection.delete_one.assert_awaited_once_with({"_id": user_id}, session=session)
    token_collection.delete_many.assert_awaited_once_with({"user_id": str(user_id)}, session=session)
    session.start_transaction.assert_called_once()


@pytest.mark.asyncio
async def test_profile_update_uses_literal_pipeline_and_never_touches_user_collection(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    user_id = PydanticObjectId()
    profile = Profile.model_construct(id=user_id, full_name="Student User")
    collection = SimpleNamespace(find_one_and_update=AsyncMock(return_value=profile.model_dump(by_alias=True)))
    user_collection = Mock()
    monkeypatch.setattr(Profile, "get_motor_collection", classmethod(lambda cls: collection))
    monkeypatch.setattr(User, "get_motor_collection", classmethod(lambda cls: user_collection))

    updated = await repository.update_profile(
        user_id,
        {
            "bio": "$secret",
            "phone": None,
            "college": "Integration University",
            "branch": "Artificial Intelligence",
            "year_of_study": "Semester 3",
            "degree": "B.Tech",
            "graduation_year": "2027",
        },
        ["$injected-skill"],
        ["Java"],
    )

    assert updated is not None
    query, pipeline = collection.find_one_and_update.await_args.args
    set_values = pipeline[0]["$set"]
    assert query["_id"] == user_id
    assert set_values["bio"] == {"$literal": "$secret"}
    assert set_values["phone"] == {"$literal": None}
    assert set_values["college"] == {"$literal": "Integration University"}
    assert set_values["branch"] == {"$literal": "Artificial Intelligence"}
    assert set_values["year_of_study"] == {"$literal": "Semester 3"}
    assert set_values["degree"] == {"$literal": "B.Tech"}
    assert set_values["graduation_year"] == {"$literal": "2027"}
    kept_skills, added_skills = set_values["skills"]["$concatArrays"]
    assert kept_skills["$filter"]["cond"]["$not"][0]["$in"][1] == {"$literal": ["Java"]}
    assert added_skills["$filter"]["input"] == {"$literal": ["$injected-skill"]}
    assert query["$expr"]["$lte"][0]["$size"] == set_values["skills"]
    user_collection.assert_not_called()


@pytest.mark.asyncio
async def test_one_thousand_profile_updates_do_not_grow_user_document(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    user_id = PydanticObjectId()
    now = datetime.now(timezone.utc)
    user_document = {
        "_id": user_id,
        "email": "student@example.com",
        "password_hash": "hashed-password",
        "role": "student",
        "is_active": True,
        "last_login_at": None,
        "created_at": now,
        "updated_at": now,
    }
    profile_document = Profile.model_construct(id=user_id, full_name="Student User").model_dump(by_alias=True)

    async def update_one_profile(query: dict, pipeline: list[dict], **kwargs: object) -> dict:
        for field, value in pipeline[0]["$set"].items():
            if isinstance(value, dict) and "$literal" in value:
                profile_document[field] = value["$literal"]
        return dict(profile_document)

    collection = SimpleNamespace(find_one_and_update=AsyncMock(side_effect=update_one_profile))
    user_collection = Mock()
    monkeypatch.setattr(Profile, "get_motor_collection", classmethod(lambda cls: collection))
    monkeypatch.setattr(User, "get_motor_collection", classmethod(lambda cls: user_collection))
    user_size_before = len(BSON.encode(user_document))

    for index in range(1000):
        await repository.update_profile(user_id, {"bio": f"profile update {index}"}, [], [])

    assert len(BSON.encode(user_document)) == user_size_before
    assert collection.find_one_and_update.await_count == 1000
    user_collection.assert_not_called()