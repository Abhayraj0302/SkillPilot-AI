package com.example.android.core.network

data class ApiException(
    val code: String,
    override val message: String,
    val httpStatus: Int,
    val fieldErrors: Map<String, String> = emptyMap()
) : Exception(message)
