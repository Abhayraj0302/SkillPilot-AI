package com.example.android.feature.auth.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.core.util.Validators
import com.example.android.feature.auth.domain.usecase.RegisterUseCase
import com.example.android.feature.auth.util.AuthErrorMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun resetState() {
        _uiState.update { currentState ->
            currentState.copy(
                isLoading = false,
                isSuccess = false,
                errorMessage = null
            )
        }
    }

    fun onFullNameChanged(fullName: String) {
        _uiState.update { currentState ->
            currentState.copy(
                fullName = fullName,
                fullNameError = null,
                errorMessage = null
            )
        }
    }

    fun onEmailChanged(email: String) {
        _uiState.update { currentState ->
            currentState.copy(
                email = email,
                emailError = null,
                errorMessage = null
            )
        }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { currentState ->
            currentState.copy(
                password = password,
                passwordError = null,
                errorMessage = null
            )
        }
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        _uiState.update { currentState ->
            currentState.copy(
                confirmPassword = confirmPassword,
                confirmPasswordError = null,
                errorMessage = null
            )
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update { currentState ->
            currentState.copy(isPasswordVisible = !currentState.isPasswordVisible)
        }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { currentState ->
            currentState.copy(isConfirmPasswordVisible = !currentState.isConfirmPasswordVisible)
        }
    }

    fun register(onSuccess: () -> Unit) {
        if (_uiState.value.isLoading || _uiState.value.isSuccess) return

        val rawFullName = _uiState.value.fullName
        val fullName = rawFullName.trim()
        val rawEmail = _uiState.value.email
        val email = rawEmail.trim().lowercase()
        val password = _uiState.value.password
        val confirmPassword = _uiState.value.confirmPassword

        val fullNameError = when {
            rawFullName.isBlank() -> "Full name is required"
            !Validators.isValidFullName(fullName) -> "Full name must be between 2 and 80 characters"
            else -> null
        }
        val emailError = when {
            rawEmail.isBlank() -> "Email is required"
            !Validators.isValidEmail(email) -> "Please enter a valid email address"
            else -> null
        }
        val passwordError = when {
            password.isBlank() -> "Password is required"
            !Validators.isValidPassword(password) -> "Password must be 8-64 characters with at least one letter and one digit"
            else -> null
        }
        val confirmPasswordError = when {
            confirmPassword.isBlank() -> "Please confirm your password"
            confirmPassword != password -> "Passwords do not match"
            else -> null
        }

        if (fullNameError != null || emailError != null || passwordError != null || confirmPasswordError != null) {
            _uiState.update { currentState ->
                currentState.copy(
                    fullNameError = fullNameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError,
                    isLoading = false
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    errorMessage = null,
                    fullNameError = null,
                    emailError = null,
                    passwordError = null,
                    confirmPasswordError = null
                )
            }
            try {
                registerUseCase(fullName = fullName, email = email, password = password)
                _uiState.update { currentState -> currentState.copy(isLoading = false, isSuccess = true) }
                delay(800)
                onSuccess()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                val errorResult = AuthErrorMapper.mapError(e)
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = errorResult.errorMessage,
                        emailError = errorResult.emailError ?: currentState.emailError,
                        passwordError = errorResult.passwordError ?: currentState.passwordError,
                        fullNameError = errorResult.fullNameError ?: currentState.fullNameError
                    )
                }
            }
        }
    }
}
