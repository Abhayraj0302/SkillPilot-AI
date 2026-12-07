package com.example.android.core.network

import com.example.android.core.datastore.TokenManager
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class TokenLifecycleTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var tokenManager: FakeTokenManager
    private lateinit var sessionManager: SessionManager
    private lateinit var baseUrl: String
    private val json = Json { ignoreUnknownKeys = true }

    private class FakeTokenManager : TokenManager {
        @Volatile var currentAccessToken: String? = "expired_access_token"
        @Volatile var currentRefreshToken: String? = "valid_refresh_token"
        @Volatile var clearTokensCalled = false

        private val accessFlow = MutableStateFlow(currentAccessToken)
        private val refreshFlow = MutableStateFlow(currentRefreshToken)

        override val cachedAccessToken: String? get() = currentAccessToken
        override val accessToken: Flow<String?> get() = accessFlow
        override val refreshToken: Flow<String?> get() = refreshFlow
        override val userId: Flow<String?> get() = MutableStateFlow(null)
        override val userEmail: Flow<String?> get() = MutableStateFlow(null)
        override val userFullName: Flow<String?> get() = MutableStateFlow(null)

        override suspend fun saveTokens(accessToken: String, refreshToken: String) {
            currentAccessToken = accessToken
            currentRefreshToken = refreshToken
            accessFlow.value = accessToken
            refreshFlow.value = refreshToken
            clearTokensCalled = false
        }

        override suspend fun saveUser(id: String, email: String, fullName: String) {}

        override suspend fun clearTokens() {
            currentAccessToken = null
            currentRefreshToken = null
            accessFlow.value = null
            refreshFlow.value = null
            clearTokensCalled = true
        }
    }

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        tokenManager = FakeTokenManager()
        sessionManager = SessionManager()
        baseUrl = mockWebServer.url("/api/v1/").toString()
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    private fun createOkHttpClient(): OkHttpClient {
        val authInterceptor = AuthInterceptor(tokenManager)
        val tokenAuthenticator = TokenAuthenticator(tokenManager, sessionManager, json)
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(2, TimeUnit.SECONDS)
            .writeTimeout(2, TimeUnit.SECONDS)
            .build()
    }

    private fun takeRequestSafely(server: MockWebServer): RecordedRequest {
        val req = server.takeRequest(3, TimeUnit.SECONDS)
        assertNotNull("Expected request to MockWebServer timed out after 3s", req)
        return req!!
    }

    // Sequence: [1] GET /api/v1/data (with expired token) -> 401
    //           [2] POST /api/v1/auth/refresh (with refresh token) -> 200 (new tokens)
    //           [3] Retried GET /api/v1/data (with new token) -> 200
    @Test(timeout = 10_000)
    fun test401ThenRefreshThenSuccess() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(401))
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"success":true,"data":{"access_token":"new_access_token","refresh_token":"new_refresh_token"}}""")
        )
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"success":true,"data":"protected_data"}""")
        )

        val client = createOkHttpClient()
        val request = Request.Builder().url(baseUrl + "data").build()
        val response = client.newCall(request).execute()

        assertTrue(response.isSuccessful)
        assertEquals("new_access_token", tokenManager.currentAccessToken)
        assertEquals("new_refresh_token", tokenManager.currentRefreshToken)

        val req1 = takeRequestSafely(mockWebServer)
        assertEquals("Bearer expired_access_token", req1.getHeader("Authorization"))

        val req2 = takeRequestSafely(mockWebServer)
        assertEquals("/api/v1/auth/refresh", req2.path)

        val req3 = takeRequestSafely(mockWebServer)
        assertEquals("Bearer new_access_token", req3.getHeader("Authorization"))
        assertEquals(3, mockWebServer.requestCount)
    }

    // Sequence: [1] Parallel GET /api/v1/resource1 & GET /api/v1/resource2 -> 401
    //           [2] Exactly ONE POST /api/v1/auth/refresh -> 200 (single_refreshed_access)
    //           [3] Both calls retried with single_refreshed_access token -> 200
    @Test(timeout = 10_000)
    fun testTwoParallel401sTriggerExactlyOneRefresh() = runBlocking {
        val refreshRequests = ConcurrentLinkedQueue<RecordedRequest>()

        mockWebServer.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                if (request.path == "/api/v1/auth/refresh") {
                    refreshRequests.add(request)
                    return MockResponse()
                        .setResponseCode(200)
                        .setBody("""{"success":true,"data":{"access_token":"single_refreshed_access","refresh_token":"single_refreshed_refresh"}}""")
                }
                val authHeader = request.getHeader("Authorization")
                return if (authHeader == "Bearer single_refreshed_access") {
                    MockResponse().setResponseCode(200).setBody("""{"success":true,"data":"ok"}""")
                } else {
                    MockResponse().setResponseCode(401)
                }
            }
        }

        val client = createOkHttpClient()
        val executor = Executors.newFixedThreadPool(2)

        val task1 = executor.submit<Boolean> {
            val req = Request.Builder().url(baseUrl + "resource1").build()
            client.newCall(req).execute().isSuccessful
        }
        val task2 = executor.submit<Boolean> {
            val req = Request.Builder().url(baseUrl + "resource2").build()
            client.newCall(req).execute().isSuccessful
        }

        val res1 = task1.get(5, TimeUnit.SECONDS)
        val res2 = task2.get(5, TimeUnit.SECONDS)
        executor.shutdown()

        assertTrue(res1)
        assertTrue(res2)
        assertEquals(1, refreshRequests.size)
        assertEquals("single_refreshed_access", tokenManager.currentAccessToken)
    }

    // Sequence: [1] GET /api/v1/data (with expired token) -> 401
    //           [2] POST /api/v1/auth/refresh -> 401 (refresh failure)
    // Assert: tokens cleared, SessionExpired emitted, call returns 401, max 2 requests total.
    @Test(timeout = 10_000)
    fun testRefreshFailureClearsTokensAndEmitsSessionExpired() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(401))
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody("""{"success":false,"error":{"code":"INVALID_TOKEN","message":"Refresh token expired"}}""")
        )

        val client = createOkHttpClient()

        val sessionEventDeferred = async {
            withTimeout(3_000) {
                sessionManager.sessionEvents.first()
            }
        }

        val request = Request.Builder().url(baseUrl + "data").build()
        val response = client.newCall(request).execute()

        assertEquals(401, response.code)
        assertTrue(tokenManager.clearTokensCalled)
        assertNull(tokenManager.currentAccessToken)

        val sessionEvent = sessionEventDeferred.await()
        assertEquals(SessionEvent.SessionExpired, sessionEvent)
        assertEquals(2, mockWebServer.requestCount)
    }

    // Sequence: [1] GET /api/v1/data -> 401
    //           [2] POST /api/v1/auth/refresh -> network error (socket disconnect)
    // Assert: clearTokensCalled is false, currentAccessToken remains unchanged.
    @Test(timeout = 10_000)
    fun testNetworkErrorDuringRefreshDoesNotLogUserOut() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(401))
        mockWebServer.enqueue(
            MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START)
        )

        val client = createOkHttpClient()
        val request = Request.Builder().url(baseUrl + "data").build()

        try {
            val response = client.newCall(request).execute()
            assertEquals(401, response.code)
        } catch (_: Exception) {
        }

        assertFalse(tokenManager.clearTokensCalled)
        assertEquals("expired_access_token", tokenManager.currentAccessToken)
    }
}
