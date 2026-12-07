package com.example.android.feature.auth.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    @SerialName("id") val id: String = "",
    @SerialName("email") val email: String = "",
    @SerialName("full_name") val fullName: String = "",
    @SerialName("role") val role: String = "student",
    @SerialName("created_at") val createdAt: String? = null
)
