from math import ceil
from typing import Any, Generic, Literal, Optional, TypeVar

from pydantic import BaseModel, Field, computed_field

T = TypeVar("T")


class ApiResponse(BaseModel, Generic[T]):
    success: bool = True
    message: str | None = None
    data: T | None = None


class ErrorDetail(BaseModel):
    code: str
    message: str
    details: Any | None = None


class ErrorResponse(BaseModel):
    success: Literal[False] = False
    error: ErrorDetail


class PageResponse(BaseModel, Generic[T]):
    items: list[T]
    page: int = Field(default=1, ge=1)
    page_size: int = Field(default=20, ge=1)
    total: int = Field(ge=0)

    @computed_field
    @property
    def total_pages(self) -> int:
        return ceil(self.total / self.page_size)