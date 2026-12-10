from fastapi import APIRouter, Depends

from app.core.deps import get_current_user
from app.core.rate_limit import limit_login, limit_refresh, limit_register
from app.core.responses import ApiResponse, ErrorResponse
from app.modules.identity import service
from app.modules.identity.models import User
from app.modules.identity.schemas import (
    LoginRequest,
    LogoutRequest,
    RefreshRequest,
    SignupRequest,
    TokenResponse,
    UserResponse,
)

router = APIRouter()
AUTH_ERROR_RESPONSES = {
    status_code: {"model": ErrorResponse, "description": description}
    for status_code, description in {
        400: "Bad request",
        401: "Authentication required or invalid credentials/token",
        403: "Account disabled or insufficient permissions",
        404: "Resource not found",
        405: "Method not allowed",
        409: "Registration conflict",
        422: "Request validation failed",
        429: "Rate limit exceeded",
    }.items()
}


@router.post(
    "/register",
    response_model=ApiResponse[TokenResponse],
    status_code=201,
    responses=AUTH_ERROR_RESPONSES,
    dependencies=[Depends(limit_register)],
)
async def register(request: SignupRequest) -> ApiResponse[TokenResponse]:
    return ApiResponse(data=await service.signup(request))


@router.post(
    "/login",
    response_model=ApiResponse[TokenResponse],
    responses=AUTH_ERROR_RESPONSES,
    dependencies=[Depends(limit_login)],
)
async def login(request: LoginRequest) -> ApiResponse[TokenResponse]:
    return ApiResponse(data=await service.login(request))


@router.post(
    "/refresh",
    response_model=ApiResponse[TokenResponse],
    responses=AUTH_ERROR_RESPONSES,
    dependencies=[Depends(limit_refresh)],
)
async def refresh(request: RefreshRequest) -> ApiResponse[TokenResponse]:
    return ApiResponse(data=await service.refresh(request))


@router.get("/me", response_model=ApiResponse[UserResponse], responses=AUTH_ERROR_RESPONSES)
async def get_me(current_user: User = Depends(get_current_user)) -> ApiResponse[UserResponse]:
    return ApiResponse(data=await service.user_response(current_user))


@router.delete("/me", response_model=ApiResponse[dict[str, bool]], responses=AUTH_ERROR_RESPONSES)
async def delete_account(current_user: User = Depends(get_current_user)) -> ApiResponse[dict[str, bool]]:
    await service.delete_account(current_user)
    return ApiResponse(data={"deleted": True})


@router.post(
    "/logout",
    response_model=ApiResponse[dict[str, bool]],
    responses=AUTH_ERROR_RESPONSES,
)
async def logout(
    request: LogoutRequest | None = None,
    current_user: User = Depends(get_current_user),
) -> ApiResponse[dict[str, bool]]:
    refresh_token = request.refresh_token if request is not None else None
    await service.logout(str(current_user.id), refresh_token)
    return ApiResponse(data={"logged_out": True})