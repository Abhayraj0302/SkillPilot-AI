import os
from collections.abc import Iterator
from unittest.mock import AsyncMock

import pytest
from fastapi.testclient import TestClient

if os.environ.get("RUN_INTEGRATION") != "1":
    os.environ.setdefault("MONGODB_URI", "mongodb://localhost:27017")
os.environ.setdefault("DB_NAME", "skillpilot_test")
os.environ.setdefault("JWT_SECRET", "test-only-jwt-secret-that-is-at-least-32-chars")


@pytest.fixture
def client(monkeypatch: pytest.MonkeyPatch) -> Iterator[TestClient]:
    from app.main import app

    monkeypatch.setattr("app.main.init_db", AsyncMock())
    monkeypatch.setattr("app.main.close_db", AsyncMock())
    with TestClient(app) as test_client:
        yield test_client