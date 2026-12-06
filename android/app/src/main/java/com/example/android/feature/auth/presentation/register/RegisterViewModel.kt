package com.example.android.feature.auth.presentation.register

import androidx.lifecycle.ViewModel
import com.example.android.core.util.Validators
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFullNameChanged(fullName: String) {
        _uiState.update { currentState ->
            currentState.copy(
                fullName = fullName,
                fullNameError = null
            )
        }
    }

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

    fun onConfirmPasswordChanged(confirmPassword: String) {
        _uiState.update { currentState ->
            currentState.copy(
                confirmPassword = confirmPassword,
                confirmPasswordError = null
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
        val fullName = _uiState.value.fullName.trim()
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password
        val confirmPassword = _uiState.value.confirmPassword

        val fullNameError = if (fullName.isBlank()) "Full name cannot be empty" else null
        val emailError = if (!Validators.isValidEmail(email)) "Please enter a valid email address" else null
        val passwordError = if (!Validators.isValidPassword(password)) "Password must be at least 6 characters" else null
        val confirmPasswordError = if (confirmPassword != password) "Passwords do not match" else null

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

        _uiState.update { currentState -> currentState.copy(isLoading = true) }
        // TODO(backend): Wire AuthRepository & token storage when backend authentication endpoint is implemented
        _uiState.update { currentState -> currentState.copy(isLoading = false) }
        onSuccess()
    }
}
