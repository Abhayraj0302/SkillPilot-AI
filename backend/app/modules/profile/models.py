from datetime import datetime
from typing import Annotated

from beanie import Document
from pydantic import Field

from app.core.base_document import utc_now


ProfileSkill = Annotated[str, Field(min_length=1, max_length=100)]


class Profile(Document):
    full_name: str = Field(max_length=80)
    bio: str | None = Field(default=None, max_length=2000)
    phone: str | None = Field(default=None, max_length=32)
    linkedin_url: str | None = Field(default=None, max_length=2048)
    github_url: str | None = Field(default=None, max_length=2048)
    portfolio_url: str | None = Field(default=None, max_length=2048)
    skills: list[ProfileSkill] = Field(default_factory=list, max_length=50)
    college: str | None = Field(default=None, max_length=160)
    branch: str | None = Field(default=None, max_length=120)
    year_of_study: str | None = Field(default=None, max_length=60)
    degree: str | None = Field(default=None, max_length=120)
    graduation_year: str | None = Field(default=None, max_length=4)
    cgpa: str | None = Field(default=None, max_length=32)
    target_role: str | None = Field(default=None, max_length=120)
    updated_at: datetime = Field(default_factory=utc_now)

    class Settings:
        name = "profiles"