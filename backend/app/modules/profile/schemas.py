from datetime import datetime
from typing import Annotated

from pydantic import (
    BaseModel,
    ConfigDict,
    EmailStr,
    Field,
    HttpUrl,
    TypeAdapter,
    field_validator,
    model_validator,
)


ProfileSkill = Annotated[str, Field(min_length=1, max_length=100)]


class ProfileSet(BaseModel):
    model_config = ConfigDict(extra="forbid", populate_by_name=True)

    full_name: str | None = Field(default=None, alias="fullName", max_length=80)
    bio: str | None = Field(default=None, max_length=2000)
    phone: str | None = Field(default=None, max_length=32)
    linkedin_url: str | None = Field(default=None, alias="linkedinUrl", max_length=2048)
    github_url: str | None = Field(default=None, alias="githubUrl", max_length=2048)
    portfolio_url: str | None = Field(default=None, alias="portfolioUrl", max_length=2048)
    college: str | None = Field(default=None, max_length=160)
    branch: str | None = Field(default=None, max_length=120)
    year_of_study: str | None = Field(default=None, alias="yearOfStudy", max_length=60)
    degree: str | None = Field(default=None, max_length=120)
    graduation_year: str | None = Field(default=None, alias="graduationYear", max_length=4)
    cgpa: str | None = Field(default=None, max_length=32)
    target_role: str | None = Field(default=None, alias="targetRole", max_length=120)

    @field_validator("linkedin_url", "github_url", "portfolio_url")
    @classmethod
    def validate_urls(cls, value: str | None) -> str | None:
        if value is not None:
            TypeAdapter(HttpUrl).validate_python(value)
        return value

    @model_validator(mode="after")
    def validate_full_name(self) -> "ProfileSet":
        if "full_name" in self.model_fields_set:
            if self.full_name is None or not self.full_name.strip():
                raise ValueError("fullName cannot be blank or null")
            self.full_name = self.full_name.strip()
        return self


class ProfileSkillChanges(BaseModel):
    model_config = ConfigDict(extra="forbid", populate_by_name=True)

    add: list[ProfileSkill] = Field(default_factory=list, max_length=50)
    remove: list[ProfileSkill] = Field(default_factory=list, max_length=50)


class ProfileUpdateRequest(BaseModel):
    model_config = ConfigDict(extra="forbid", populate_by_name=True)

    set_fields: ProfileSet = Field(default_factory=ProfileSet, alias="set")
    skills: ProfileSkillChanges | None = None

    @model_validator(mode="after")
    def validate_nonempty_patch(self) -> "ProfileUpdateRequest":
        if not self.set_fields.model_fields_set and not (
            self.skills is not None and self.skills.model_fields_set
        ):
            raise ValueError("At least one profile field must be provided")
        return self


class ProfileResponse(BaseModel):
    model_config = ConfigDict(populate_by_name=True)

    id: str
    full_name: str = Field(alias="fullName")
    email: EmailStr
    bio: str | None = None
    phone: str | None = None
    linkedin_url: str | None = Field(default=None, alias="linkedinUrl")
    github_url: str | None = Field(default=None, alias="githubUrl")
    portfolio_url: str | None = Field(default=None, alias="portfolioUrl")
    skills: list[str] = Field(default_factory=list)
    college: str | None = None
    branch: str | None = None
    year_of_study: str | None = Field(default=None, alias="yearOfStudy")
    degree: str | None = None
    graduation_year: str | None = Field(default=None, alias="graduationYear")
    cgpa: str | None = None
    target_role: str | None = Field(default=None, alias="targetRole")
    updated_at: datetime = Field(alias="updatedAt")