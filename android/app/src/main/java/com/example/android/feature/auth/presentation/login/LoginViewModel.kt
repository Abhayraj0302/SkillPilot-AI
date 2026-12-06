package com.example.android.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import com.example.android.core.util.Validators
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(email: String) {
        _uiState.update { currentState ->
            currentState.copy(
                email = email,
                emailError = null
            )
        }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { currentState ->
            currentState.copy(
                password = password,
                passwordError = null
            )
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update { currentState ->
            currentState.copy(isPasswordVisible = !currentState.isPasswordVisible)
        }
    }

    fun login(onSuccess: () -> Unit) {
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password

        val emailError = if (!Validators.isValidEmail(email)) "Please enter a valid email address" else null
        val passwordError = if (!Validators.isValidPassword(password)) "Password must be at least 6 characters" else null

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

        _uiState.update { currentState -> currentState.copy(isLoading = true) }
        // TODO(backend): Wire AuthRepository & token storage when backend authentication endpoint is implemented
        _uiState.update { currentState -> currentState.copy(isLoading = false) }
        onSuccess()
    }
}
