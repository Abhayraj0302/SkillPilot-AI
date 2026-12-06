package com.example.android.feature.auth.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.core.util.Validators
import com.example.android.feature.auth.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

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
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password
        val confirmPassword = _uiState.value.confirmPassword

        val emailError = if (email.isNotEmpty() && !Validators.isValidEmail(email)) "Please enter a valid email address" else null
        val passwordError = if (password.isNotEmpty() && !Validators.isValidPassword(password)) "Password must be at least 6 characters" else null
        val confirmPasswordError = if (password.isNotEmpty() && confirmPassword != password) "Passwords do not match" else null

        if (emailError != null || passwordError != null || confirmPasswordError != null) {
            _uiState.update { currentState ->
                currentState.copy(
                    fullNameError = null,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError,
                    isLoading = false
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { currentState -> currentState.copy(isLoading = true) }
            try {
                authRepository.register()
                _uiState.update { currentState -> currentState.copy(isLoading = false) }
                onSuccess()
            } catch (_: Exception) {
                _uiState.update { currentState -> currentState.copy(isLoading = false) }
            }
        }
    }
}
