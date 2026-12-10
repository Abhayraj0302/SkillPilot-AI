package com.example.android.core.network

import com.example.android.core.datastore.TokenManager
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        if (
            path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        ) {
            return chain.proceed(originalRequest)
        }

        val expectedAccountId = originalRequest.header(EXPECTED_ACCOUNT_ID_HEADER)
        if (expectedAccountId != null && expectedAccountId != tokenManager.cachedUserId) {
            throw IOException("Refusing to authenticate a queued operation for a different account")
        }

        if (expectedAccountId != null && originalRequest.header("Authorization").isNullOrBlank()) {
            throw IOException("Queued profile operation is missing its account-bound authorization")
        }

        if (expectedAccountId != null) return chain.proceed(originalRequest)

        val token = tokenManager.cachedAccessToken

        val request = if (!token.isNullOrBlank() && originalRequest.header("Authorization") == null) {
            originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(request)
    }

    private companion object {
        const val EXPECTED_ACCOUNT_ID_HEADER = "X-Expected-Account-Id"
    }
}
