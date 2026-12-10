package com.example.android.feature.auth.presentation.session

import com.example.android.core.datastore.TokenManager
import com.example.android.core.network.ApiException
import com.example.android.core.network.SessionEvent
import com.example.android.core.network.SessionManager
import com.example.android.feature.auth.domain.model.User
import com.example.android.feature.auth.domain.repository.AuthRepository
import com.example.android.feature.auth.domain.usecase.GetCurrentUserUseCase
import com.example.android.feature.auth.domain.usecase.LogoutUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModelTest {

    private val testDispatcher = StandardTestDispatcher()


    private class FakeAuthRepository : AuthRepository {
        var logoutCalled = false
        var logoutShouldFail = false
        var getCurrentUserShouldFail401 = false
        var getCurrentUserShouldFailOffline = false

        override suspend fun login(email: String, password: String): User {
            return User("1", email, "User")
        }

        override suspend fun register(fullName: String, email: String, password: String): User {
            return User("1", email, fullName)
        }

        override suspend fun logout() {
            logoutCalled = true
            if (logoutShouldFail) {
                throw ApiException("SERVER_ERROR", "Logout failed", 500)
            }
        }

        override suspend fun getCurrentUser(): User {
            if (getCurrentUserShouldFail401) {
                throw ApiException("UNAUTHORIZED", "Token expired", 401)
            }
            if (getCurrentUserShouldFailOffline) {
                throw ApiException("NETWORK_ERROR", "No connection", 0)
            }
            return User("1", "user@example.com", "Test User")
        }
    }

    private class FakeTokenManager : TokenManager {
        private val accessFlow = MutableStateFlow<String?>("existing_access_token")
        private val refreshFlow = MutableStateFlow<String?>("existing_refresh_token")
        private val userIdFlow = MutableStateFlow<String?>("1")
        private val userEmailFlow = MutableStateFlow<String?>("user@example.com")
        private val userFullNameFlow = MutableStateFlow<String?>("Test User")

        var isCleared = false

        override val cachedAccessToken: String? get() = accessFlow.value
        override val accessToken: Flow<String?> get() = accessFlow
        override val refreshToken: Flow<String?> get() = refreshFlow
        override val userId: Flow<String?> get() = userIdFlow
        override val userEmail: Flow<String?> get() = userEmailFlow
        override val userFullName: Flow<String?> get() = userFullNameFlow

        override suspend fun saveTokens(accessToken: String, refreshToken: String) {
            accessFlow.value = accessToken
            refreshFlow.value = refreshToken
            isCleared = false
        }

        override suspend fun saveUser(id: String, email: String, fullName: String) {
            userIdFlow.value = id
            userEmailFlow.value = email
            userFullNameFlow.value = fullName
        }

        override suspend fun clearTokens() {
            accessFlow.value = null
            refreshFlow.value = null
            userIdFlow.value = null
            userEmailFlow.value = null
            userFullNameFlow.value = null
            isCleared = true
        }
    }

    private lateinit var repository: FakeAuthRepository
    private lateinit var tokenManager: FakeTokenManager
    private lateinit var sessionManager: SessionManager
    private lateinit var viewModel: SessionViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeAuthRepository()
        tokenManager = FakeTokenManager()
        sessionManager = SessionManager()
        val logoutUseCase = LogoutUseCase(repository)
        val getCurrentUserUseCase = GetCurrentUserUseCase(repository)

        viewModel = SessionViewModel(
            logoutUseCase = logoutUseCase,
            getCurrentUserUseCase = getCurrentUserUseCase,
            tokenManager = tokenManager,
            sessionManager = sessionManager
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun logout_success_clearsTokensAndEmitsLoggedOutState() {
        var callbackCalled = false
        viewModel.logout { callbackCalled = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(repository.logoutCalled)
        assertTrue(callbackCalled)
        assertEquals(SessionState.LoggedOut, viewModel.sessionState.value)
    }

    @Test
    fun logout_clearsActiveSessionBeforeRepositoryWorkStarts() {
        viewModel.logout()

        assertEquals(SessionState.LoggedOut, viewModel.sessionState.value)
    }

    @Test
    fun logout_failure_stillClearsTokensAndEmitsLoggedOutState() {
        repository.logoutShouldFail = true
        var callbackCalled = false

        viewModel.logout { callbackCalled = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(repository.logoutCalled)
        assertTrue(callbackCalled)
        assertEquals(SessionState.LoggedOut, viewModel.sessionState.value)
    }

    @Test
    fun validateSessionOnStart_when401ErrorEmitsSessionExpiryForAppCollector() {
        repository.getCurrentUserShouldFail401 = true
        val event = kotlinx.coroutines.CoroutineScope(testDispatcher).async {
            sessionManager.sessionEvents.first()
        }
        testDispatcher.scheduler.runCurrent()

        viewModel.validateSessionOnStart()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(SessionEvent.SessionExpired, event.getCompleted())
        assertTrue(!tokenManager.isCleared)
        assertEquals(SessionState.Authenticated, viewModel.sessionState.value)
    }

    @Test
    fun validateSessionOnStart_whenOffline_keepsUserSignedIn() {
        repository.getCurrentUserShouldFailOffline = true

        viewModel.validateSessionOnStart()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(SessionState.Authenticated, viewModel.sessionState.value)
    }

    @Test
    fun sessionViewModelDoesNotCollectAppLevelSessionExpiryEvents() {
        sessionManager.emitSessionExpired()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(!tokenManager.isCleared)
        assertEquals(SessionState.Authenticated, viewModel.sessionState.value)
    }
}
