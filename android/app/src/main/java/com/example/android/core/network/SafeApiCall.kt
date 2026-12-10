package com.example.android.core.network

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.Response
import java.io.IOException

private val defaultJson = Json {
    ignoreUnknownKeys = true
}

fun parseFieldErrors(details: JsonElement?): Map<String, String> {
    if (details == null || details !is JsonArray) return emptyMap()
    val map = mutableMapOf<String, String>()
    for (element in details) {
        if (element is JsonObject) {
            val location = element["location"] as? JsonArray
            val fieldName = location?.lastOrNull()?.jsonPrimitive?.contentOrNull
            val msg = element["message"]?.jsonPrimitive?.contentOrNull
            if (!fieldName.isNullOrBlank() && !msg.isNullOrBlank()) {
                map[fieldName] = msg
            }
        }
    }
    return map
}

fun <T> Response<ApiResponse<T>>.unwrapOrThrow(json: Json = defaultJson): T {
    val httpCode = code()
    if (isSuccessful) {
        val body = body()
            ?: throw ApiException(
                code = "EMPTY_BODY",
                message = "Response body is empty",
                httpStatus = httpCode
            )
        if (body.success) {
            return body.data
                ?: throw ApiException(
                    code = "NULL_DATA",
                    message = "Response data is null",
                    httpStatus = httpCode
                )
        } else {
            val errCode = body.error?.code?.takeIf { it.isNotBlank() } ?: "UNKNOWN_ERROR"
            val errMsg = body.error?.message?.takeIf { it.isNotBlank() } ?: body.message ?: "Unknown server error"
            val fieldErrors = parseFieldErrors(body.error?.details)
            throw ApiException(
                code = errCode,
                message = errMsg,
                httpStatus = httpCode,
                fieldErrors = fieldErrors,
                details = body.error?.details
            )
        }
    } else {
        val errorBodyStr = errorBody()?.string()
        var parsedCode: String? = null
        var parsedMsg: String? = null
        var fieldErrors: Map<String, String> = emptyMap()
        var parsedDetails: JsonElement? = null

        if (!errorBodyStr.isNullOrBlank()) {
            try {
                val parsed = json.decodeFromString<ApiResponse<Unit>>(errorBodyStr)
                parsedCode = parsed.error?.code?.takeIf { it.isNotBlank() }
                parsedMsg = parsed.error?.message?.takeIf { it.isNotBlank() }
                fieldErrors = parseFieldErrors(parsed.error?.details)
                parsedDetails = parsed.error?.details
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }

        val finalCode = parsedCode ?: "HTTP_$httpCode"
        val finalMsg = parsedMsg ?: message().takeIf { it.isNotBlank() } ?: "HTTP error $httpCode"
        throw ApiException(
            code = finalCode,
            message = finalMsg,
            httpStatus = httpCode,
            fieldErrors = fieldErrors,
            details = parsedDetails
        )
    }
}

fun Response<ApiResponse<Unit>>.unwrapUnitOrThrow(json: Json = defaultJson) {
    val httpCode = code()
    if (isSuccessful) {
        val body = body()
            ?: throw ApiException(
                code = "EMPTY_BODY",
                message = "Response body is empty",
                httpStatus = httpCode
            )
        if (!body.success) {
            val errCode = body.error?.code?.takeIf { it.isNotBlank() } ?: "UNKNOWN_ERROR"
            val errMsg = body.error?.message?.takeIf { it.isNotBlank() } ?: body.message ?: "Unknown server error"
            val fieldErrors = parseFieldErrors(body.error?.details)
            throw ApiException(
                code = errCode,
                message = errMsg,
                httpStatus = httpCode,
                fieldErrors = fieldErrors,
                details = body.error?.details
            )
        }
    } else {
        val errorBodyStr = errorBody()?.string()
        var parsedCode: String? = null
        var parsedMsg: String? = null
        var fieldErrors: Map<String, String> = emptyMap()
        var parsedDetails: JsonElement? = null

        if (!errorBodyStr.isNullOrBlank()) {
            try {
                val parsed = json.decodeFromString<ApiResponse<Unit>>(errorBodyStr)
                parsedCode = parsed.error?.code?.takeIf { it.isNotBlank() }
                parsedMsg = parsed.error?.message?.takeIf { it.isNotBlank() }
                fieldErrors = parseFieldErrors(parsed.error?.details)
                parsedDetails = parsed.error?.details
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }

        val finalCode = parsedCode ?: "HTTP_$httpCode"
        val finalMsg = parsedMsg ?: message().takeIf { it.isNotBlank() } ?: "HTTP error $httpCode"
        throw ApiException(
            code = finalCode,
            message = finalMsg,
            httpStatus = httpCode,
            fieldErrors = fieldErrors,
            details = parsedDetails
        )
    }
}

suspend fun <T> executeApiCall(
    json: Json = defaultJson,
    apiCall: suspend () -> Response<ApiResponse<T>>
): T {
    return try {
        apiCall().unwrapOrThrow(json)
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiException) {
        throw e
    } catch (e: IOException) {
        throw ApiException(
            code = "NETWORK_ERROR",
            message = "Can't reach the server. Check your connection.",
            httpStatus = 0
        )
    } catch (e: Exception) {
        throw ApiException(
            code = "UNEXPECTED_ERROR",
            message = e.localizedMessage ?: "An unexpected error occurred",
            httpStatus = 0
        )
    }
}

suspend fun executeApiCallUnit(
    json: Json = defaultJson,
    apiCall: suspend () -> Response<ApiResponse<Unit>>
) {
    try {
        apiCall().unwrapUnitOrThrow(json)
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiException) {
        throw e
    } catch (e: IOException) {
        throw ApiException(
            code = "NETWORK_ERROR",
            message = "Can't reach the server. Check your connection.",
            httpStatus = 0
        )
    } catch (e: Exception) {
        throw ApiException(
            code = "UNEXPECTED_ERROR",
            message = e.localizedMessage ?: "An unexpected error occurred",
            httpStatus = 0
        )
    }
}

suspend fun <T> safeApiCall(
    json: Json = defaultJson,
    apiCall: suspend () -> Response<ApiResponse<T>>
): NetworkResult<T> {
    return try {
        val data = executeApiCall(json, apiCall)
        NetworkResult.Success(data)
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiException) {
        NetworkResult.Error(
            message = e.message,
            code = e.httpStatus,
            errorCode = e.code
        )
    } catch (e: Exception) {
        NetworkResult.Error(
            message = e.localizedMessage ?: "An unexpected error occurred",
            throwable = e
        )
    }
}

suspend fun safeApiCallUnit(
    json: Json = defaultJson,
    apiCall: suspend () -> Response<ApiResponse<Unit>>
): NetworkResult<Unit> {
    return try {
        executeApiCallUnit(json, apiCall)
        NetworkResult.Success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiException) {
        NetworkResult.Error(
            message = e.message,
            code = e.httpStatus,
            errorCode = e.code
        )
    } catch (e: Exception) {
        NetworkResult.Error(
            message = e.localizedMessage ?: "An unexpected error occurred",
            throwable = e
        )
    }
}
