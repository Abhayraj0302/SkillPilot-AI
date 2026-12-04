package com.example.android.feature.careergoal.domain.usecase

import com.example.android.feature.careergoal.domain.repository.CareerGoalRepository
import javax.inject.Inject

class SaveCareerGoalUseCase @Inject constructor(
    private val repository: CareerGoalRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
