package com.example.android.feature.auth.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequestDto(
    @SerialName("email") val email: String = "",
    @SerialName("password") val password: String = "",
    @SerialName("full_name") val fullName: String = ""
)
