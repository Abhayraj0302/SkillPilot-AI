package com.example.android.feature.profile.data.remote

import com.example.android.core.network.ApiResponse
import com.example.android.feature.profile.data.remote.dto.ProfileUpdateRequestDto
import com.example.android.feature.profile.data.remote.dto.StudentProfileDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH

interface ProfileApi {
    @GET("profile")
    suspend fun getProfile(
        @Header("If-None-Match") ifNoneMatch: String?,
        @Header("X-Expected-Account-Id") expectedAccountId: String,
        @Header("Authorization") authorization: String
    ): Response<ApiResponse<StudentProfileDto>>

    @PATCH("profile")
    suspend fun updateProfile(
        @Body request: ProfileUpdateRequestDto,
        @Header("X-Expected-Account-Id") expectedAccountId: String,
        @Header("Authorization") authorization: String
    ): Response<ApiResponse<StudentProfileDto>>
}
