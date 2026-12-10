package com.example.android.core.network

import kotlinx.serialization.json.JsonElement

data class ApiException(
    val code: String,
    override val message: String,
    val httpStatus: Int,
    val fieldErrors: Map<String, String> = emptyMap(),
    val details: JsonElement? = null
) : Exception(message)
