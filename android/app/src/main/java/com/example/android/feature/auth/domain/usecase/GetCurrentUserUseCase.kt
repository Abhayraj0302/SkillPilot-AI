package com.example.android.feature.auth.domain.usecase

import com.example.android.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
