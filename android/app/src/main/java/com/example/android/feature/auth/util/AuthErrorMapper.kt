package com.example.android.feature.auth.util

import com.example.android.core.network.ApiException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class AuthErrorResult(
    val errorMessage: String?,
    val emailError: String? = null,
    val passwordError: String? = null,
    val fullNameError: String? = null
)

object AuthErrorMapper {
    fun mapError(throwable: Throwable): AuthErrorResult {
        if (throwable is ConnectException ||
            throwable is UnknownHostException ||
            throwable is SocketTimeoutException ||
            throwable is IOException) {
            return AuthErrorResult(
                errorMessage = "Can't reach the server. Check your connection."
            )
        }
        if (throwable !is ApiException) {
            return AuthErrorResult(
                errorMessage = throwable.localizedMessage ?: "Can't reach the server. Check your connection."
            )
        }

        return when (throwable.code) {
            "EMAIL_EXISTS" -> AuthErrorResult(
                errorMessage = "User with this email already exists",
                emailError = "User with this email already exists"
            )
            "INVALID_CREDENTIALS" -> AuthErrorResult(
                errorMessage = "Invalid email or password"
            )
            "VALIDATION_ERROR" -> {
                val emailErr = throwable.fieldErrors["email"]
                val passErr = throwable.fieldErrors["password"]
                val nameErr = throwable.fieldErrors["full_name"] ?: throwable.fieldErrors["fullName"]
                val generalMsg = throwable.message.takeIf { it.isNotBlank() && !it.startsWith("{") } ?: "Validation failed. Please check your inputs."
                AuthErrorResult(
                    errorMessage = generalMsg,
                    emailError = emailErr,
                    passwordError = passErr,
                    fullNameError = nameErr
                )
            }
            "RATE_LIMITED" -> AuthErrorResult(
                errorMessage = "Too many attempts, try again in a few seconds."
            )
            "NETWORK_ERROR" -> AuthErrorResult(
                errorMessage = "Can't reach the server. Check your connection."
            )
            "ACCOUNT_DISABLED" -> AuthErrorResult(
                errorMessage = "Your account has been disabled. Please contact support."
            )
            "INVALID_TOKEN", "UNAUTHORIZED" -> AuthErrorResult(
                errorMessage = "Session expired or invalid token. Please sign in again."
            )
            else -> {
                val cleanMsg = throwable.message.takeIf { it.isNotBlank() && !it.startsWith("{") } ?: "An unexpected error occurred. Please try again."
                AuthErrorResult(errorMessage = cleanMsg)
            }
        }
    }
}
