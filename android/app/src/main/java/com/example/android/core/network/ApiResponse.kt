package com.example.android.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ApiResponse<T>(
    @SerialName("success") val success: Boolean,
    @SerialName("message") val message: String? = null,
    @SerialName("data") val data: T? = null,
    @SerialName("error") val error: ApiError? = null
)

@Serializable
data class ApiError(
    @SerialName("code") val code: String = "",
    @SerialName("message") val message: String = "",
    @SerialName("details") val details: JsonElement? = null
)
