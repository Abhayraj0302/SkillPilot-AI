from unittest.mock import AsyncMock, MagicMock

import certifi
import pytest

from app.core import database


@pytest.mark.asyncio
@pytest.mark.parametrize(
    ("uri", "uses_ca_file"),
    [
        ("mongodb+srv://user:password@cluster.example/", True),
        ("mongodb://localhost:27017", False),
        ("mongodb://user:password@cluster.mongodb.net/", True),
    ],
)
async def test_init_db_pings_and_sets_tls_options(
    monkeypatch: pytest.MonkeyPatch,
    uri: str,
    uses_ca_file: bool,
) -> None:
    mongo_client = MagicMock()
    mongo_client.admin.command = AsyncMock(return_value={"setName": "rs0"})
    mongo_client.__getitem__.return_value = MagicMock()
    client_factory = MagicMock(return_value=mongo_client)
    init_beanie = AsyncMock()
    monkeypatch.setattr(database.settings, "MONGODB_URI", uri)
    monkeypatch.setattr(database, "AsyncIOMotorClient", client_factory)
    monkeypatch.setattr(database, "init_beanie", init_beanie)

    await database.init_db()

    options = client_factory.call_args.kwargs
    assert options["tz_aware"] is True
    if uses_ca_file:
        assert options["tlsCAFile"] == certifi.where()
    else:
        assert "tlsCAFile" not in options
    mongo_client.admin.command.assert_awaited_once_with("hello")
    init_beanie.assert_awaited_once()
    await database.close_db()


@pytest.mark.asyncio
async def test_init_db_closes_client_and_sanitizes_ping_failure(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    mongo_client = MagicMock()
    mongo_client.admin.command = AsyncMock(side_effect=TimeoutError("secret connection details"))
    client_factory = MagicMock(return_value=mongo_client)
    init_beanie = AsyncMock()
    monkeypatch.setattr(database.settings, "MONGODB_URI", "mongodb://localhost:27017")
    monkeypatch.setattr(database, "AsyncIOMotorClient", client_factory)
    monkeypatch.setattr(database, "init_beanie", init_beanie)

    with pytest.raises(RuntimeError, match=r"MongoDB ping failed \(TimeoutError\)") as error:
        await database.init_db()

    assert "secret connection details" not in str(error.value)
    mongo_client.close.assert_called_once()
    init_beanie.assert_not_awaited()
    assert database.client is None
    assert database.database is None


@pytest.mark.asyncio
@pytest.mark.parametrize("hello", [{"setName": "rs0"}, {"msg": "isdbgrid"}])
async def test_init_db_accepts_deployments_that_support_transactions(
    monkeypatch: pytest.MonkeyPatch,
    hello: dict[str, str],
) -> None:
    mongo_client = MagicMock()
    mongo_client.admin.command = AsyncMock(return_value=hello)
    monkeypatch.setattr(database, "AsyncIOMotorClient", MagicMock(return_value=mongo_client))
    monkeypatch.setattr(database, "init_beanie", AsyncMock())

    await database.init_db()

    assert database.client is mongo_client
    await database.close_db()


@pytest.mark.asyncio
async def test_init_db_rejects_standalone_server_without_transactions(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    mongo_client = MagicMock()
    mongo_client.admin.command = AsyncMock(return_value={"isWritablePrimary": True})
    init_beanie = AsyncMock()
    monkeypatch.setattr(database, "AsyncIOMotorClient", MagicMock(return_value=mongo_client))
    monkeypatch.setattr(database, "init_beanie", init_beanie)

    with pytest.raises(RuntimeError, match="replica set"):
        await database.init_db()

    mongo_client.close.assert_called_once()
    init_beanie.assert_not_awaited()
    assert database.client is None
