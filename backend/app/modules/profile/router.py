from fastapi import APIRouter, Depends, Header, Response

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
        404: "Profile not found",
        422: "Request validation failed",
    }.items()
}


@router.get(
    "",
    response_model=ApiResponse[ProfileResponse],
    responses={**PROFILE_ERROR_RESPONSES, 304: {"description": "Profile representation has not changed"}},
)
async def get_profile(
    response: Response,
    if_none_match: str | None = Header(default=None, alias="If-None-Match"),
    current_user: User = Depends(get_current_user),
) -> ApiResponse[ProfileResponse] | Response:
    profile = await service.get_profile(current_user)
    etag = service.profile_etag(profile)
    response.headers["ETag"] = etag
    if if_none_match is not None and any(
        tag.strip() == "*" or tag.strip().removeprefix("W/") == etag
        for tag in if_none_match.split(",")
    ):
        return Response(status_code=304, headers={"ETag": etag})
    return ApiResponse(data=profile)


@router.patch("", response_model=ApiResponse[ProfileResponse], responses=PROFILE_ERROR_RESPONSES)
async def update_profile(
    request: ProfileUpdateRequest,
    response: Response,
    current_user: User = Depends(get_current_user),
) -> ApiResponse[ProfileResponse]:
    profile = await service.update_profile(current_user, request)
    response.headers["ETag"] = service.profile_etag(profile)
    return ApiResponse(data=profile)