package com.example.android.feature.auth.presentation.login

import com.example.android.core.network.ApiException
import com.example.android.feature.auth.domain.model.User
import com.example.android.feature.auth.domain.repository.AuthRepository
import com.example.android.feature.auth.domain.usecase.LoginUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeAuthRepository : AuthRepository {
        var shouldFail = false
        var failMessage = "Invalid credentials"
        var lastEmail: String? = null
        var lastPassword: String? = null

        override suspend fun login(email: String, password: String): User {
            lastEmail = email
            lastPassword = password
            if (shouldFail) {
                throw ApiException("INVALID_CREDENTIALS", failMessage, 401)
            }
            return User("1", email, "Test User")
        }

        override suspend fun register(fullName: String, email: String, password: String): User {
            throw ApiException("NOT_IMPLEMENTED", "Not implemented", 500)
        }

        override suspend fun logout() {}
        override suspend fun getCurrentUser(): User = User("1", "test@example.com", "Test User")
    }

    private lateinit var repository: FakeAuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeAuthRepository()
        viewModel = LoginViewModel(LoginUseCase(repository))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun login_blankEmail_setsEmailError() {
        viewModel.onEmailChanged("   ")
        viewModel.onPasswordChanged("Password123")

        var successCalled = false
        viewModel.login { successCalled = true }

        assertNotNull(viewModel.uiState.value.emailError)
        assertFalse(successCalled)
    }

    @Test
    fun login_blankPassword_setsPasswordError() {
        viewModel.onEmailChanged("user@example.com")
        viewModel.onPasswordChanged("")

        var successCalled = false
        viewModel.login { successCalled = true }

        assertNotNull(viewModel.uiState.value.passwordError)
        assertFalse(successCalled)
    }

    @Test
    fun login_legacyPasswordFormat_callsUseCaseAndTriggersSuccess() {
        viewModel.onEmailChanged("user@example.com")
        viewModel.onPasswordChanged("short")

        var successCalled = false
        viewModel.login { successCalled = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("user@example.com", repository.lastEmail)
        assertEquals("short", repository.lastPassword)
        assertNull(viewModel.uiState.value.errorMessage)
        assertTrue(successCalled)
    }

    @Test
    fun login_validCredentials_callsUseCaseAndTriggersSuccess() {
        viewModel.onEmailChanged("User@Example.com ")
        viewModel.onPasswordChanged("Password123")

        var successCalled = false
        viewModel.login { successCalled = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("user@example.com", repository.lastEmail)
        assertNull(viewModel.uiState.value.errorMessage)
        assertTrue(successCalled)
    }

    @Test
    fun login_apiError_setsErrorMessage() {
        repository.shouldFail = true
        repository.failMessage = "Invalid credentials provided"

        viewModel.onEmailChanged("user@example.com")
        viewModel.onPasswordChanged("Password123")

        var successCalled = false
        viewModel.login { successCalled = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Invalid email or password", viewModel.uiState.value.errorMessage)
        assertFalse(successCalled)
    }
}
