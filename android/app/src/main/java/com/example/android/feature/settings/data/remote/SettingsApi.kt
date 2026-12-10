package com.example.android.feature.settings.data.remote

import com.example.android.core.network.ApiResponse
import com.example.android.feature.settings.data.remote.dto.AccountDeletionResponseDto
import retrofit2.Response
import retrofit2.http.DELETE

interface SettingsApi {
    @DELETE("auth/me")
    suspend fun deleteAccount(): Response<ApiResponse<AccountDeletionResponseDto>>
}
