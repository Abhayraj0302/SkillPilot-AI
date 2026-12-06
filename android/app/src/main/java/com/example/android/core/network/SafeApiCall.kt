package com.example.android.core.network

import kotlinx.coroutines.CancellationException
import retrofit2.Response

suspend fun <T> safeApiCall(apiCall: suspend () -> Response<ApiResponse<T>>): NetworkResult<T> {
    return try {
        val response = apiCall()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                if (body.success && body.data != null) {
                    NetworkResult.Success(body.data)
                } else if (body.success && body.data == null) {
                    @Suppress("UNCHECKED_CAST")
                    NetworkResult.Success(Unit as T)
                } else {
                    NetworkResult.Error(
                        message = body.error ?: "Unknown server error",
                        code = response.code()
                    )
                }
            } else {
                NetworkResult.Error(
                    message = "Response body is empty",
                    code = response.code()
                )
            }
        } else {
            val errorMsg = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
                ?: response.message().takeIf { it.isNotBlank() }
                ?: "HTTP error ${response.code()}"
            NetworkResult.Error(
                message = errorMsg,
                code = response.code()
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        NetworkResult.Error(
            message = e.localizedMessage ?: "An unexpected error occurred",
            throwable = e
        )
    }
}
