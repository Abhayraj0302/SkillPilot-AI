package com.example.android.feature.learning.domain.usecase

import com.example.android.feature.learning.domain.repository.LearningRepository
import javax.inject.Inject

class GetResourceUseCase @Inject constructor(
    private val repository: LearningRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
