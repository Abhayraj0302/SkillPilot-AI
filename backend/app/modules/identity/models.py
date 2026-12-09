from datetime import datetime
from enum import Enum

from pymongo import ASCENDING, IndexModel
from pydantic import BaseModel, Field

from app.core.base_document import BaseDocument


class Role(str, Enum):
    STUDENT = "student"
    PROFESSIONAL = "professional"
    FACULTY = "faculty"
    INSTITUTION_ADMIN = "institution_admin"
    INDUSTRY_ADMIN = "industry_admin"
    PLATFORM_ADMIN = "platform_admin"


class StudentMetadata(BaseModel):
    bio: str | None = None
    phone: str | None = None
    linkedin_url: str | None = None
    github_url: str | None = None
    portfolio_url: str | None = None
    skills: list[str] = Field(default_factory=list)
    college: str | None = None
    branch: str | None = None
    year_of_study: str | None = None
    cgpa: str | None = None
    target_role: str | None = None
    resume_file_name: str | None = None
    resume_uploaded_date: str | None = None
    is_resume_verified: bool | None = None


class User(BaseDocument):
    email: str
    password_hash: str
    full_name: str
    role: Role = Role.STUDENT
    metadata: StudentMetadata = Field(default_factory=StudentMetadata)
    is_active: bool = True
    last_login_at: datetime | None = None

    class Settings:
        name = "users"
        indexes = [IndexModel([("email", ASCENDING)], unique=True)]


class RefreshToken(BaseDocument):
    user_id: str
    jti: str
    token_hash: str
    expires_at: datetime
    revoked: bool = False
    revoked_at: datetime | None = None

    class Settings:
        name = "refresh_tokens"
        indexes = [
            IndexModel([("user_id", ASCENDING)]),
            IndexModel([("jti", ASCENDING)], unique=True),
            IndexModel([("expires_at", ASCENDING)], expireAfterSeconds=0),
        ]