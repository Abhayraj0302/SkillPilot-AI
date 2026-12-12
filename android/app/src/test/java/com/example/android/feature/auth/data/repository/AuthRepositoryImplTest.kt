package com.example.android.feature.auth.data.repository

import com.example.android.core.datastore.TokenManager
import com.example.android.core.network.ApiException
import com.example.android.core.network.ApiResponse
import com.example.android.core.sync.ProfileAccountLifecycleController
import com.example.android.feature.auth.data.mapper.AuthMapper
import com.example.android.feature.auth.data.remote.AuthApi
import com.example.android.feature.auth.data.remote.dto.LoginRequestDto
import com.example.android.feature.auth.data.remote.dto.LogoutRequestDto
import com.example.android.feature.auth.data.remote.dto.LogoutResponseDto
import com.example.android.feature.auth.data.remote.dto.RefreshRequestDto
import com.example.android.feature.auth.data.remote.dto.RegisterRequestDto
import com.example.android.feature.auth.data.remote.dto.TokenResponseDto
import com.example.android.feature.auth.data.remote.dto.UserDto
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class AuthRepositoryImplTest {

    private class FakeProfileAccountLifecycle : ProfileAccountLifecycleController {
        val authenticatedAccounts = mutableListOf<String>()
        var failure: Exception? = null

        override suspend fun onApplicationStarted() = Unit
        override suspend fun onAuthenticated(accountId: String) {
            authenticatedAccounts += accountId
            failure?.let { throw it }
        }
        override suspend fun onForegrounded() = Unit
        override suspend fun purgeAccount(accountId: String) = Unit
    }

    private class FakeAuthApi : AuthApi {
        var shouldFail = false
        var failStatusCode = 401
        var failErrorCode = "INVALID_CREDENTIALS"
        var failMessage = "Invalid credentials"
        var credentialsClearedWhenLogoutStarted: (() -> Boolean)? = null
        var wasCredentialsClearedWhenLogoutStarted: Boolean? = null
        var authorizationOnLogout: String? = null
        var logoutGate: CompletableDeferred<Unit>? = null
        var logoutCompleted = false

        override suspend fun register(request: RegisterRequestDto): Response<ApiResponse<TokenResponseDto>> {
            if (shouldFail) {
                val errorBodyStr = """{"success":false,"error":{"code":"$failErrorCode","message":"$failMessage","details":null}}"""
                return Response.error(failStatusCode, errorBodyStr.toResponseBody("application/json".toMediaType()))
            }
            return Response.success(
                ApiResponse(
                    success = true,
                    data = TokenResponseDto(
                        accessToken = "valid_access_token",
                        refreshToken = "valid_refresh_token",
                        user = UserDto(id = "user_reg_1", email = request.email, fullName = request.fullName)
                    )
                )
            )
        }

        override suspend fun login(request: LoginRequestDto): Response<ApiResponse<TokenResponseDto>> {
            if (shouldFail) {
                val errorBodyStr = """{"success":false,"error":{"code":"$failErrorCode","message":"$failMessage","details":null}}"""
                return Response.error(failStatusCode, errorBodyStr.toResponseBody("application/json".toMediaType()))
            }
            return Response.success(
                ApiResponse(
                    success = true,
                    data = TokenResponseDto(
                        accessToken = "valid_access_token",
                        refreshToken = "valid_refresh_token",
                        user = UserDto(id = "user_login_1", email = request.email, fullName = "LoggedIn User")
                    )
                )
            )
        }

        override suspend fun refreshToken(request: RefreshRequestDto): Response<ApiResponse<TokenResponseDto>> {
            return Response.success(
                ApiResponse(
                    success = true,
                    data = TokenResponseDto(
                        accessToken = "new_access_token",
                        refreshToken = "new_refresh_token"
                    )
                )
            )
        }

        override suspend fun logout(
            request: LogoutRequestDto,
            authorization: String?
        ): Response<ApiResponse<LogoutResponseDto>> {
            wasCredentialsClearedWhenLogoutStarted = credentialsClearedWhenLogoutStarted?.invoke()
            authorizationOnLogout = authorization
            logoutGate?.await()
            logoutCompleted = true
            if (shouldFail) {
                return Response.error(500, "Server error".toResponseBody("text/plain".toMediaType()))
            }
            return Response.success(ApiResponse(success = true, data = LogoutResponseDto(loggedOut = true)))
        }

        override suspend fun getMe(authorization: String?): Response<ApiResponse<UserDto>> {
            return Response.success(
                ApiResponse(
                    success = true,
                    data = UserDto(id = "me_user_id", email = "me@example.com", fullName = "Me User")
                )
            )
        }
    }

    private class TestTokenManager : TokenManager {
        var savedAccessToken: String? = null
        var savedRefreshToken: String? = null
        var savedUserId: String? = null
        var isCleared = false

        private val refreshFlow = MutableStateFlow<String?>("initial_refresh_token")
        private val accessFlow = MutableStateFlow<String?>(null)
        private val userIdFlow = MutableStateFlow<String?>(null)
        private val userEmailFlow = MutableStateFlow<String?>(null)
        private val userFullNameFlow = MutableStateFlow<String?>(null)

        override val cachedAccessToken: String? get() = savedAccessToken
        override val accessToken: Flow<String?> get() = accessFlow
        override val refreshToken: Flow<String?> get() = refreshFlow
        override val userId: Flow<String?> get() = userIdFlow
        override val userEmail: Flow<String?> get() = userEmailFlow
        override val userFullName: Flow<String?> get() = userFullNameFlow

        override suspend fun saveTokens(accessToken: String, refreshToken: String) {
            savedAccessToken = accessToken
            savedRefreshToken = refreshToken
            accessFlow.value = accessToken
            refreshFlow.value = refreshToken
            isCleared = false
        }

        override suspend fun saveUser(id: String, email: String, fullName: String) {
            savedUserId = id
            userIdFlow.value = id
            userEmailFlow.value = email
            userFullNameFlow.value = fullName
        }

        override suspend fun clearTokens() {
            savedAccessToken = null
            savedRefreshToken = null
            savedUserId = null
            isCleared = true
            accessFlow.value = null
            refreshFlow.value = null
            userIdFlow.value = null
            userEmailFlow.value = null
            userFullNameFlow.value = null
        }
    }

    private lateinit var api: FakeAuthApi
    private lateinit var tokenManager: TestTokenManager
    private lateinit var profileLifecycle: FakeProfileAccountLifecycle
    private lateinit var repository: AuthRepositoryImpl
    private val uncaughtErrors = mutableListOf<Throwable>()
    private val applicationScope = CoroutineScope(
        SupervisorJob() + Dispatchers.Unconfined + CoroutineExceptionHandler { _, error -> uncaughtErrors += error }
    )

    @Before
    fun setUp() {
        api = FakeAuthApi()
        tokenManager = TestTokenManager()
        profileLifecycle = FakeProfileAccountLifecycle()
        repository = AuthRepositoryImpl(api, tokenManager, AuthMapper(), profileLifecycle, applicationScope)
    }

    @Test
    fun login_success_savesBothTokensAndReturnsUser() = runBlocking {
        api.shouldFail = false

        val user = repository.login("test@example.com", "Password123")

        assertEquals("valid_access_token", tokenManager.savedAccessToken)
        assertEquals("valid_refresh_token", tokenManager.savedRefreshToken)
        assertEquals("user_login_1", user.id)
        assertEquals("test@example.com", user.email)
        assertEquals(listOf("user_login_1"), profileLifecycle.authenticatedAccounts)
    }

    @Test
    fun authenticationSucceedsWhenBackgroundProfileSyncFails() = runBlocking {
        profileLifecycle.failure = IOException("timeout")

        val loggedIn = repository.login("test@example.com", "Password123")
        val registered = repository.register("Abhay Raj", "abhay@example.com", "Password123")
        val current = repository.getCurrentUser()

        assertEquals("user_login_1", loggedIn.id)
        assertEquals("user_reg_1", registered.id)
        assertEquals("me_user_id", current.id)
        assertEquals(listOf("user_login_1", "user_reg_1", "me_user_id"), profileLifecycle.authenticatedAccounts)
        assertEquals(emptyList<Throwable>(), uncaughtErrors)
    }

    @Test
    fun switchingAccountsPreservesThePreviousQueueAndAuthenticatesOnlyTheNewAccount() = runBlocking {
        tokenManager.saveUser("previous-user", "previous@example.com", "Previous User")

        val user = repository.login("test@example.com", "Password123")

        assertEquals(listOf("user_login_1"), profileLifecycle.authenticatedAccounts)
        assertEquals("user_login_1", user.id)
        assertEquals("user_login_1", tokenManager.savedUserId)
    }

    @Test
    fun loginFailurePreservesExistingSession() = runBlocking {
        tokenManager.saveTokens("existing-access", "existing-refresh")
        tokenManager.saveUser("existing-user", "existing@example.com", "Existing User")
        api.shouldFail = true
        api.failStatusCode = 401
        api.failMessage = "Invalid credentials"

        try {
            repository.login("test@example.com", "WrongPassword123")
            fail("Expected ApiException to be thrown")
        } catch (e: ApiException) {
            assertEquals("INVALID_CREDENTIALS", e.code)
            assertEquals(401, e.httpStatus)
        }

        assertEquals("existing-access", tokenManager.savedAccessToken)
        assertEquals("existing-refresh", tokenManager.savedRefreshToken)
        assertEquals("existing-user", tokenManager.savedUserId)
    }

    @Test
    fun logout_clearsLocalCredentialsBeforeRemoteRevocation() = runBlocking {
        tokenManager.saveTokens("access-token", "refresh-token")
        tokenManager.saveUser("account-1", "user@example.com", "User")
        api.credentialsClearedWhenLogoutStarted = { tokenManager.isCleared }

        repository.logout()

        assertEquals(true, api.wasCredentialsClearedWhenLogoutStarted)
        assertEquals("Bearer access-token", api.authorizationOnLogout)
        assertTrue(tokenManager.isCleared)
    }

    @Test
    fun logoutReturnsWithoutWaitingForRemoteRevocation() = runBlocking {
        tokenManager.saveTokens("access-token", "refresh-token")
        tokenManager.saveUser("account-1", "user@example.com", "User")
        val remoteLogoutGate = CompletableDeferred<Unit>()
        api.logoutGate = remoteLogoutGate

        repository.logout()

        assertTrue(tokenManager.isCleared)
        assertEquals(false, api.logoutCompleted)
        remoteLogoutGate.complete(Unit)
        assertTrue(api.logoutCompleted)
    }

    @Test
    fun register_success_savesBothTokensAndReturnsUser() = runBlocking {
        api.shouldFail = false

        val user = repository.register("Abhay Raj", "abhay@example.com", "Password123")

        assertEquals("valid_access_token", tokenManager.savedAccessToken)
        assertEquals("valid_refresh_token", tokenManager.savedRefreshToken)
        assertEquals("user_reg_1", user.id)
        assertEquals("Abhay Raj", user.fullName)
    }

    @Test
    fun register_failurePreservesExistingSession() = runBlocking {
        tokenManager.saveTokens("existing-access", "existing-refresh")
        tokenManager.saveUser("existing-user", "existing@example.com", "Existing User")
        api.shouldFail = true
        api.failStatusCode = 409
        api.failErrorCode = "EMAIL_EXISTS"
        api.failMessage = "User with this email already exists"

        try {
            repository.register("Abhay Raj", "existing@example.com", "Password123")
            fail("Expected ApiException to be thrown")
        } catch (e: ApiException) {
            assertEquals("EMAIL_EXISTS", e.code)
            assertEquals(409, e.httpStatus)
        }

        assertEquals("existing-access", tokenManager.savedAccessToken)
        assertEquals("existing-refresh", tokenManager.savedRefreshToken)
        assertEquals("existing-user", tokenManager.savedUserId)
    }

    @Test
    fun logout_alwaysClearsLocalTokensEvenIfApiFails() = runBlocking {
        tokenManager.savedAccessToken = "old_access"
        tokenManager.savedRefreshToken = "old_refresh"
        api.shouldFail = true

        repository.logout()

        assertTrue(tokenManager.isCleared)
        assertNull(tokenManager.savedAccessToken)
        assertNull(tokenManager.savedRefreshToken)
    }

    @Test
    fun getCurrentUser_callsGetMeAndReturnsUser() = runBlocking {
        val user = repository.getCurrentUser()

        assertEquals("me_user_id", user.id)
        assertEquals("me@example.com", user.email)
        assertEquals("Me User", user.fullName)
    }
}
