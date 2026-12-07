package com.example.android.feature.auth.domain.usecase

import com.example.android.feature.auth.domain.model.User
import com.example.android.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(fullName: String, email: String, password: String): User {
        return repository.register(fullName, email, password)
    }
}
