package com.example.android.feature.auth.data.remote

import com.example.android.core.network.ApiResponse
import com.example.android.feature.auth.data.remote.dto.LoginRequestDto
import com.example.android.feature.auth.data.remote.dto.LogoutRequestDto
import com.example.android.feature.auth.data.remote.dto.LogoutResponseDto
import com.example.android.feature.auth.data.remote.dto.RefreshRequestDto
import com.example.android.feature.auth.data.remote.dto.RegisterRequestDto
import com.example.android.feature.auth.data.remote.dto.TokenResponseDto
import com.example.android.feature.auth.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): Response<ApiResponse<TokenResponseDto>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<ApiResponse<TokenResponseDto>>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshRequestDto): Response<ApiResponse<TokenResponseDto>>

    @POST("auth/logout")
    suspend fun logout(
        @Body request: LogoutRequestDto = LogoutRequestDto(),
        @Header("Authorization") authorization: String? = null
    ): Response<ApiResponse<LogoutResponseDto>>

    @GET("auth/me")
    suspend fun getMe(
        @Header("Authorization") authorization: String? = null
    ): Response<ApiResponse<UserDto>>

}
