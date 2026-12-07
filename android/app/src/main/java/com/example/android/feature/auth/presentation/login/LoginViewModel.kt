package com.example.android.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.core.util.Validators
import com.example.android.feature.auth.domain.usecase.LoginUseCase
import com.example.android.feature.auth.util.AuthErrorMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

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

    fun togglePasswordVisibility() {
        _uiState.update { currentState ->
            currentState.copy(isPasswordVisible = !currentState.isPasswordVisible)
        }
    }

    fun login(onSuccess: () -> Unit) {
        if (_uiState.value.isLoading) return

        val rawEmail = _uiState.value.email
        val email = rawEmail.trim().lowercase()
        val password = _uiState.value.password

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

        if (emailError != null || passwordError != null) {
            _uiState.update { currentState ->
                currentState.copy(
                    emailError = emailError,
                    passwordError = passwordError,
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
                    emailError = null,
                    passwordError = null
                )
            }
            try {
                loginUseCase(email = email, password = password)
                _uiState.update { currentState -> currentState.copy(isLoading = false) }
                onSuccess()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                val errorResult = AuthErrorMapper.mapError(e)
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = errorResult.errorMessage,
                        emailError = errorResult.emailError ?: currentState.emailError,
                        passwordError = errorResult.passwordError ?: currentState.passwordError
                    )
                }
            }
        }
    }
}
