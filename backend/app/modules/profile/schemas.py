from pydantic import BaseModel, ConfigDict, EmailStr, Field


class ProfileMetadata(BaseModel):
    model_config = ConfigDict(extra="forbid", populate_by_name=True)

    college: str | None = None
    branch: str | None = None
    year_of_study: str | None = Field(default=None, alias="yearOfStudy")
    cgpa: str | None = None
    target_role: str | None = Field(default=None, alias="targetRole")
    resume_file_name: str | None = Field(default=None, alias="resumeFileName")
    resume_uploaded_date: str | None = Field(default=None, alias="resumeUploadedDate")
    is_resume_verified: bool | None = Field(default=None, alias="isResumeVerified")


class ProfileUpdateRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")

    metadata: ProfileMetadata


class ProfileResponse(BaseModel):
    model_config = ConfigDict(populate_by_name=True)

    id: str
    full_name: str = Field(alias="fullName")
    email: EmailStr
    metadata: ProfileMetadata