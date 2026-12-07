package com.example.android.feature.auth.presentation.register

import com.example.android.core.network.ApiException
import com.example.android.feature.auth.domain.model.User
import com.example.android.feature.auth.domain.repository.AuthRepository
import com.example.android.feature.auth.domain.usecase.RegisterUseCase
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
class RegisterViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeAuthRepository : AuthRepository {
        var shouldFail = false
        var failMessage = "User with this email already exists"
        var errorCode = "EMAIL_EXISTS"
        var lastFullName: String? = null
        var lastEmail: String? = null

        override suspend fun login(email: String, password: String): User = User("1", email, "User")

        override suspend fun register(fullName: String, email: String, password: String): User {
            lastFullName = fullName
            lastEmail = email
            if (shouldFail) {
                throw ApiException(errorCode, failMessage, 409)
            }
            return User("1", email, fullName)
        }

        override suspend fun logout() {}
        override suspend fun getCurrentUser(): User = User("1", "test@example.com", "Test User")
    }

    private lateinit var repository: FakeAuthRepository
    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeAuthRepository()
        viewModel = RegisterViewModel(RegisterUseCase(repository))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun register_passwordMismatch_setsConfirmPasswordError() {
        viewModel.onFullNameChanged("Abhay Raj")
        viewModel.onEmailChanged("user@example.com")
        viewModel.onPasswordChanged("Password123")
        viewModel.onConfirmPasswordChanged("Different123")

        var successCalled = false
        viewModel.register { successCalled = true }

        assertNotNull(viewModel.uiState.value.confirmPasswordError)
        assertFalse(successCalled)
    }

    @Test
    fun register_validData_callsUseCaseAndTriggersSuccess() {
        viewModel.onFullNameChanged(" Abhay Raj ")
        viewModel.onEmailChanged(" User@Example.com ")
        viewModel.onPasswordChanged("Password123")
        viewModel.onConfirmPasswordChanged("Password123")

        var successCalled = false
        viewModel.register { successCalled = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Abhay Raj", repository.lastFullName)
        assertEquals("user@example.com", repository.lastEmail)
        assertNull(viewModel.uiState.value.errorMessage)
        assertTrue(successCalled)
    }

    @Test
    fun register_emailExistsError_setsEmailErrorAndErrorMessage() {
        repository.shouldFail = true

        viewModel.onFullNameChanged("Abhay Raj")
        viewModel.onEmailChanged("user@example.com")
        viewModel.onPasswordChanged("Password123")
        viewModel.onConfirmPasswordChanged("Password123")

        var successCalled = false
        viewModel.register { successCalled = true }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("User with this email already exists", viewModel.uiState.value.errorMessage)
        assertEquals("User with this email already exists", viewModel.uiState.value.emailError)
        assertFalse(successCalled)
    }
}
