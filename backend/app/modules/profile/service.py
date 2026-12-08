from app.modules.identity.models import StudentMetadata, User
from app.modules.identity import repository
from app.modules.profile.schemas import ProfileMetadata, ProfileResponse, ProfileUpdateRequest


def profile_response(user: User) -> ProfileResponse:
    metadata = getattr(user, "metadata", StudentMetadata())
    return ProfileResponse(
        id=str(user.id),
        full_name=user.full_name,
        email=user.email,
        metadata=ProfileMetadata.model_validate(metadata.model_dump()),
    )


async def update_profile(user: User, request: ProfileUpdateRequest) -> ProfileResponse:
    current_metadata = getattr(user, "metadata", StudentMetadata())
    metadata_values = current_metadata.model_dump()
    metadata_values.update(request.metadata.model_dump(exclude_unset=True))
    user.metadata = StudentMetadata(**metadata_values)
    await repository.save_user(user)
    return profile_response(user)