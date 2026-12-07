from fastapi.testclient import TestClient

from app.core.responses import ApiResponse, PageResponse
from app.core.security import (
    create_access_token,
    create_refresh_token,
    decode_token,
    hash_password,
    verify_password,
)
from app.main import app


def test_password_hash_and_verification() -> None:
    password = "a-long-test-password"
    password_hash = hash_password(password)

    assert password_hash != password
    assert verify_password(password, password_hash)
    assert not verify_password("wrong-password", password_hash)


def test_access_and_refresh_tokens_have_distinct_types() -> None:
    access_token = create_access_token({"sub": "user-123"})
    refresh_token = create_refresh_token({"sub": "user-123"})

    assert decode_token(access_token)["type"] == "access"
    assert decode_token(refresh_token)["type"] == "refresh"


def test_response_models() -> None:
    response = ApiResponse[str](data="ready")
    page = PageResponse[int](items=[1, 2], page=1, page_size=2, total=5)

    assert response.model_dump()["data"] == "ready"
    assert page.total_pages == 3


def test_health_and_openapi_endpoints() -> None:
    with TestClient(app) as client:
        health_response = client.get("/health")
        docs_response = client.get("/docs")

    assert health_response.status_code == 200
    assert health_response.json()["data"]["status"] == "ok"
    assert docs_response.status_code == 200