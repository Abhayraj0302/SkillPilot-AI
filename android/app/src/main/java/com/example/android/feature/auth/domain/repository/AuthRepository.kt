package com.example.android.feature.auth.domain.repository

import com.example.android.feature.auth.domain.model.AuthTokens
import com.example.android.feature.auth.domain.model.User

interface AuthRepository {
    suspend fun login(): AuthTokens
    suspend fun register(): AuthTokens
    suspend fun logout()
    suspend fun getCurrentUser(): User
}
