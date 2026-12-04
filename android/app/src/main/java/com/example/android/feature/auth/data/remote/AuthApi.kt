package com.example.android.feature.auth.data.remote

import com.example.android.feature.auth.data.remote.dto.AuthResponseDto
import com.example.android.feature.auth.data.remote.dto.LoginRequestDto
import com.example.android.feature.auth.data.remote.dto.RegisterRequestDto
import com.example.android.feature.auth.data.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): AuthResponseDto

    @POST("auth/refresh")
    suspend fun refreshToken(): AuthResponseDto

    @POST("auth/logout")
    suspend fun logout()

    @GET("auth/me")
    suspend fun getMe(): UserDto
}
