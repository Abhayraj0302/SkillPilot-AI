import hashlib
import json

from app.core.exceptions import ApiException
from app.modules.identity import repository
from app.modules.identity.models import User
from app.modules.profile.models import Profile
from app.modules.profile.schemas import ProfileResponse, ProfileUpdateRequest


def profile_response(user: User, profile: Profile) -> ProfileResponse:
    return ProfileResponse(
        id=str(profile.id),
        full_name=profile.full_name,
        email=user.email,
        bio=profile.bio,
        phone=profile.phone,
        linkedin_url=profile.linkedin_url,
        github_url=profile.github_url,
        portfolio_url=profile.portfolio_url,
        skills=profile.skills,
        college=profile.college,
        branch=profile.branch,
        year_of_study=profile.year_of_study,
        degree=profile.degree,
        graduation_year=profile.graduation_year,
        cgpa=profile.cgpa,
        target_role=profile.target_role,
        updated_at=profile.updated_at,
    )


async def get_profile(user: User) -> ProfileResponse:
    profile = await repository.get_profile_by_user_id(user.id)
    if profile is None:
        raise ApiException(status_code=404, code="PROFILE_NOT_FOUND", message="Profile was not found")
    return profile_response(user, profile)


async def update_profile(user: User, request: ProfileUpdateRequest) -> ProfileResponse:
    set_values = request.set_fields.model_dump(exclude_unset=True)
    skills_add = request.skills.add if request.skills is not None else []
    skills_remove = request.skills.remove if request.skills is not None else []
    profile = await repository.update_profile(user.id, set_values, skills_add, skills_remove)
    if profile is None:
        current_profile = await repository.get_profile_by_user_id(user.id)
        if current_profile is None:
            raise ApiException(status_code=404, code="PROFILE_NOT_FOUND", message="Profile was not found")
        raise ApiException(
            status_code=422,
            code="VALIDATION_ERROR",
            message="Profile skills cannot exceed 50 items",
            details=[
                {
                    "location": ["body", "skills"],
                    "message": "The resulting skills list cannot exceed 50 items",
                    "type": "value_error",
                }
            ],
        )
    return profile_response(user, profile)


def profile_etag(profile: ProfileResponse) -> str:
    serialized = json.dumps(
        profile.model_dump(mode="json", by_alias=True),
        sort_keys=True,
        separators=(",", ":"),
        ensure_ascii=False,
    )
    return f'"{hashlib.sha256(serialized.encode("utf-8")).hexdigest()}"'