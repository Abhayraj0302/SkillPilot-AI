package com.example.android.core.network

import com.example.android.core.datastore.TokenManager
import kotlinx.serialization.json.Json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException
import java.util.concurrent.TimeUnit

class AuthInterceptorAccountBindingTest {
    private class FakeTokenManager(
        override val cachedAccessToken: String?,
        override val cachedUserId: String?,
        refreshTokenValue: String? = "refresh-token"
    ) : TokenManager {
        override val accessToken: Flow<String?> = MutableStateFlow(cachedAccessToken)
        override val refreshToken: Flow<String?> = MutableStateFlow(refreshTokenValue)
        override val userId: Flow<String?> = MutableStateFlow(cachedUserId)
        override val userEmail: Flow<String?> = MutableStateFlow(null)
        override val userFullName: Flow<String?> = MutableStateFlow(null)
        var clearTokensCount = 0
        override suspend fun saveTokens(accessToken: String, refreshToken: String) = Unit
        override suspend fun saveUser(id: String, email: String, fullName: String) = Unit
        override suspend fun clearTokens() {
            clearTokensCount += 1
        }
    }

    @Test
    fun refusesToAttachAnyCredentialsWhenQueuedAccountDoesNotMatchCurrentSession() {
        val server = MockWebServer()
        server.start()
        try {
            val client = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(FakeTokenManager("account-b-token", "account-b")))
                .build()
            val request = Request.Builder()
                .url(server.url("/api/v1/profile"))
                .header("X-Expected-Account-Id", "account-a")
                .header("Authorization", "Bearer captured-account-a-token")
                .build()

            try {
                client.newCall(request).execute().close()
                fail("Expected account mismatch to stop the request")
            } catch (error: IOException) {
                assertEquals("Refusing to authenticate a queued operation for a different account", error.message)
            }

            assertNull(server.takeRequest(100, TimeUnit.MILLISECONDS))
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun keepsCapturedAccountTokenInsteadOfReplacingItWithAnotherCachedToken() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(200))
        server.start()
        try {
            val client = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(FakeTokenManager("new-account-a-token", "account-a")))
                .build()
            val request = Request.Builder()
                .url(server.url("/api/v1/profile"))
                .header("X-Expected-Account-Id", "account-a")
                .header("Authorization", "Bearer captured-account-a-token")
                .build()

            client.newCall(request).execute().close()

            val sentRequest = server.takeRequest()
            assertEquals("Bearer captured-account-a-token", sentRequest.getHeader("Authorization"))
            assertEquals("account-a", sentRequest.getHeader("X-Expected-Account-Id"))
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun temporaryRefreshFailurePreservesSessionButExplicitRejectionClearsIt() {
        listOf(500 to false, 401 to true).forEach { (refreshStatus, shouldClearSession) ->
            val server = MockWebServer()
            server.enqueue(MockResponse().setResponseCode(401))
            server.enqueue(MockResponse().setResponseCode(refreshStatus))
            server.start()
            try {
                val tokenManager = FakeTokenManager("expired-access", "account-a")
                val sessionManager = SessionManager()
                val client = OkHttpClient.Builder()
                    .authenticator(TokenAuthenticator(tokenManager, sessionManager, Json))
                    .build()
                val response = client.newCall(
                    Request.Builder()
                        .url(server.url("/api/v1/profile"))
                        .header("Authorization", "Bearer expired-access")
                        .header("X-Expected-Account-Id", "account-a")
                        .build()
                ).execute()

                assertEquals(401, response.code)
                assertEquals(if (shouldClearSession) 1 else 0, tokenManager.clearTokensCount)
                assertEquals(2, server.requestCount)
                response.close()
            } finally {
                server.shutdown()
            }
        }
    }

    @Test
    fun missingRefreshTokenDoesNotClearSession() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(401))
        server.start()
        try {
            val tokenManager = FakeTokenManager("expired-access", "account-a", refreshTokenValue = null)
            val client = OkHttpClient.Builder()
                .authenticator(TokenAuthenticator(tokenManager, SessionManager(), Json))
                .build()
            val response = client.newCall(
                Request.Builder()
                    .url(server.url("/api/v1/profile"))
                    .header("Authorization", "Bearer expired-access")
                    .header("X-Expected-Account-Id", "account-a")
                    .build()
            ).execute()

            assertEquals(401, response.code)
            assertEquals(0, tokenManager.clearTokensCount)
            assertEquals(1, server.requestCount)
            response.close()
        } finally {
            server.shutdown()
        }
    }
}