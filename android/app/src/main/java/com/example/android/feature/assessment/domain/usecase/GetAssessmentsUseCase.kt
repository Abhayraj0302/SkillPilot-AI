package com.example.android.feature.assessment.domain.usecase

import com.example.android.feature.assessment.domain.repository.AssessmentRepository
import javax.inject.Inject

class GetAssessmentsUseCase @Inject constructor(
    private val repository: AssessmentRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
