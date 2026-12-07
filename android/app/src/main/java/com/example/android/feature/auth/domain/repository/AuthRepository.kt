package com.example.android.feature.auth.domain.repository

import com.example.android.feature.auth.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): User
    suspend fun register(fullName: String, email: String, password: String): User
    suspend fun logout()
    suspend fun getCurrentUser(): User
}
