package com.example.android.feature.auth.data.repository

import com.example.android.core.di.ApplicationScope
import com.example.android.core.datastore.TokenManager
import com.example.android.core.network.executeApiCall
import com.example.android.core.sync.ProfileAccountLifecycleController
import com.example.android.feature.auth.data.mapper.AuthMapper
import com.example.android.feature.auth.data.remote.AuthApi
import com.example.android.feature.auth.data.remote.dto.LoginRequestDto
import com.example.android.feature.auth.data.remote.dto.LogoutRequestDto
import com.example.android.feature.auth.data.remote.dto.RegisterRequestDto
import com.example.android.feature.auth.domain.model.User
import com.example.android.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenManager: TokenManager,
    private val mapper: AuthMapper,
    private val profileAccountLifecycle: ProfileAccountLifecycleController,
    @param:ApplicationScope private val applicationScope: CoroutineScope
) : AuthRepository {

    override suspend fun login(email: String, password: String): User {
        val tokenResponse = executeApiCall {
            api.login(LoginRequestDto(email = email, password = password))
        }
        val userDto = tokenResponse.user ?: executeApiCall {
            api.getMe("Bearer ${tokenResponse.accessToken}")
        }
        val user = mapper.toDomain(userDto)
        tokenManager.saveSession(tokenResponse.accessToken, tokenResponse.refreshToken, user.id, user.email, user.fullName)
        syncProfileInBackground(user.id)
        return user
    }

    override suspend fun register(fullName: String, email: String, password: String): User {
        val tokenResponse = executeApiCall {
            api.register(RegisterRequestDto(fullName = fullName, email = email, password = password))
        }
        val userDto = tokenResponse.user ?: executeApiCall {
            api.getMe("Bearer ${tokenResponse.accessToken}")
        }
        val user = mapper.toDomain(userDto)
        tokenManager.saveSession(tokenResponse.accessToken, tokenResponse.refreshToken, user.id, user.email, user.fullName)
        syncProfileInBackground(user.id)
        return user
    }

    override suspend fun logout() {
        val credentials = withContext(NonCancellable) {
            val accessToken = try {
                tokenManager.accessToken.firstOrNull()
            } catch (_: Exception) {
                null
            }
            val refreshToken = try {
                tokenManager.refreshToken.firstOrNull()
            } catch (_: Exception) {
                null
            }
            tokenManager.clearTokens()
            accessToken to refreshToken
        }

        if (!credentials.second.isNullOrBlank()) {
            applicationScope.launch {
                try {
                    executeApiCall {
                        api.logout(
                            request = LogoutRequestDto(refreshToken = credentials.second),
                            authorization = credentials.first?.let { "Bearer $it" }
                        )
                    }
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    // Best-effort server-side revocation after local logout is complete.
                }
            }
        }
    }


    private fun syncProfileInBackground(accountId: String) {
        applicationScope.launch {
            try {
                profileAccountLifecycle.onAuthenticated(accountId)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                // Best effort: a failed profile pull must not crash the app; the foreground refresh retries it.
            }
        }
    }

    override suspend fun getCurrentUser(): User {
        val userDto = executeApiCall { api.getMe() }
        val user = mapper.toDomain(userDto)
        tokenManager.saveUser(user.id, user.email, user.fullName)
        syncProfileInBackground(user.id)
        return user
    }
}
