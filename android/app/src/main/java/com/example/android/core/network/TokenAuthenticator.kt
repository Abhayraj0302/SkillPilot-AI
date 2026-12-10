package com.example.android.core.network

import com.example.android.core.datastore.TokenManager
import com.example.android.feature.auth.data.remote.dto.RefreshRequestDto
import com.example.android.feature.auth.data.remote.dto.TokenResponseDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class TokenAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val sessionManager: SessionManager,
    private val json: Json
) : Authenticator {

    private val refreshClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .build()

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (
            path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        ) {
            return null
        }

        if (responseCount(response) >= 2) {
            return null
        }

        val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")
        val expectedAccountId = response.request.header("X-Expected-Account-Id")
        if (expectedAccountId != null && tokenManager.cachedUserId != expectedAccountId) return null

        val currentAccessToken = tokenManager.cachedAccessToken
            ?: runBlocking { tokenManager.accessToken.firstOrNull() }

        if (!currentAccessToken.isNullOrBlank() && currentAccessToken != failedToken) {
            return response.request.newBuilder()
                .header("Authorization", "Bearer $currentAccessToken")
                .build()
        }

        val currentRefreshToken = runBlocking { tokenManager.refreshToken.firstOrNull() }

        if (currentRefreshToken.isNullOrBlank()) {
            return null
        }

        val refreshRequestBody = json.encodeToString(
            RefreshRequestDto.serializer(),
            RefreshRequestDto(refreshToken = currentRefreshToken)
        ).toRequestBody("application/json".toMediaType())

        val refreshUrl = response.request.url.newBuilder()
            .encodedPath("/api/v1/auth/refresh")
            .query(null)
            .fragment(null)
            .build()

        val refreshRequest = Request.Builder()
            .url(refreshUrl)
            .post(refreshRequestBody)
            .build()

        return try {
            refreshClient.newCall(refreshRequest).execute().use { refreshResponse ->
                if (refreshResponse.isSuccessful) {
                    val responseBody = refreshResponse.body?.string() ?: return null
                    val apiResponse = json.decodeFromString<ApiResponse<TokenResponseDto>>(responseBody)
                    val tokenData = apiResponse.data
                    if (apiResponse.success && tokenData != null) {
                        if (expectedAccountId != null &&
                            (tokenManager.cachedUserId != expectedAccountId ||
                                tokenData.user?.id?.let { it != expectedAccountId } == true)
                        ) {
                            return null
                        }
                        runBlocking {
                            tokenManager.saveTokens(tokenData.accessToken, tokenData.refreshToken)
                            tokenData.user?.let { user ->
                                tokenManager.saveUser(user.id, user.email, user.fullName)
                            }
                        }
                        response.request.newBuilder()
                            .header("Authorization", "Bearer ${tokenData.accessToken}")
                            .build()
                    } else {
                        null
                    }
                } else {
                    if (refreshResponse.code == 401 || refreshResponse.code == 400 || refreshResponse.code == 403) {
                        runBlocking { tokenManager.clearTokens() }
                        sessionManager.emitSessionExpired()
                    }
                    null
                }
            }
        } catch (_: IOException) {
            null
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
