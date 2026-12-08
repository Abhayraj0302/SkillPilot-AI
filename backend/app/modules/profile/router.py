from fastapi import APIRouter, Depends

from app.core.deps import get_current_user
from app.core.responses import ApiResponse, ErrorResponse
from app.modules.identity.models import User
from app.modules.profile import service
from app.modules.profile.schemas import ProfileResponse, ProfileUpdateRequest

router = APIRouter()
PROFILE_ERROR_RESPONSES = {
    status_code: {"model": ErrorResponse, "description": description}
    for status_code, description in {
        401: "Authentication required",
        403: "Account disabled",
        422: "Request validation failed",
    }.items()
}


@router.get("", response_model=ApiResponse[ProfileResponse], responses=PROFILE_ERROR_RESPONSES)
async def get_profile(
    current_user: User = Depends(get_current_user),
) -> ApiResponse[ProfileResponse]:
    return ApiResponse(data=service.profile_response(current_user))


@router.patch("", response_model=ApiResponse[ProfileResponse], responses=PROFILE_ERROR_RESPONSES)
async def update_profile(
    request: ProfileUpdateRequest,
    current_user: User = Depends(get_current_user),
) -> ApiResponse[ProfileResponse]:
    return ApiResponse(data=await service.update_profile(current_user, request))