package com.example.android.feature.auth.data.repository

import com.example.android.core.datastore.TokenManager
import com.example.android.feature.auth.data.remote.AuthApi
import com.example.android.feature.auth.domain.model.AuthTokens
import com.example.android.feature.auth.domain.model.User
import com.example.android.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun login(): AuthTokens {
        tokenManager.saveTokens("access_token", "refresh_token")
        return AuthTokens("access_token", "refresh_token")
    }

    override suspend fun register(): AuthTokens {
        tokenManager.saveTokens("access_token", "refresh_token")
        return AuthTokens("access_token", "refresh_token")
    }

    override suspend fun logout() {
        tokenManager.clearTokens()
    }

    override suspend fun getCurrentUser(): User {
        return User("1")
    }
}
