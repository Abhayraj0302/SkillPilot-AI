package com.example.android.feature.auth.data.repository

import com.example.android.core.datastore.TokenManager
import com.example.android.core.network.executeApiCall
import com.example.android.feature.auth.data.mapper.AuthMapper
import com.example.android.feature.auth.data.remote.AuthApi
import com.example.android.feature.auth.data.remote.dto.LoginRequestDto
import com.example.android.feature.auth.data.remote.dto.LogoutRequestDto
import com.example.android.feature.auth.data.remote.dto.RegisterRequestDto
import com.example.android.feature.auth.domain.model.User
import com.example.android.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenManager: TokenManager,
    private val mapper: AuthMapper
) : AuthRepository {

    override suspend fun login(email: String, password: String): User {
        val tokenResponse = executeApiCall {
            api.login(LoginRequestDto(email = email, password = password))
        }
        tokenManager.saveTokens(tokenResponse.accessToken, tokenResponse.refreshToken)
        val userDto = tokenResponse.user ?: executeApiCall { api.getMe() }
        val user = mapper.toDomain(userDto)
        tokenManager.saveUser(user.id, user.email, user.fullName)
        return user
    }

    override suspend fun register(fullName: String, email: String, password: String): User {
        val tokenResponse = executeApiCall {
            api.register(RegisterRequestDto(fullName = fullName, email = email, password = password))
        }
        tokenManager.saveTokens(tokenResponse.accessToken, tokenResponse.refreshToken)
        val userDto = tokenResponse.user ?: executeApiCall { api.getMe() }
        val user = mapper.toDomain(userDto)
        tokenManager.saveUser(user.id, user.email, user.fullName)
        return user
    }

    override suspend fun logout() {
        try {
            val refreshToken = tokenManager.refreshToken.firstOrNull()
            if (!refreshToken.isNullOrBlank()) {
                api.logout(LogoutRequestDto(refreshToken = refreshToken))
            }
        } catch (_: Exception) {
            // Best-effort logout call
        } finally {
            tokenManager.clearTokens()
        }
    }

    override suspend fun getCurrentUser(): User {
        val userDto = executeApiCall { api.getMe() }
        val user = mapper.toDomain(userDto)
        tokenManager.saveUser(user.id, user.email, user.fullName)
        return user
    }
}
