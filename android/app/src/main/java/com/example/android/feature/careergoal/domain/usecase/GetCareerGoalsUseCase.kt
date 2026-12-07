package com.example.android.feature.careergoal.domain.usecase

import com.example.android.feature.careergoal.domain.repository.CareerGoalRepository
import javax.inject.Inject

class GetCareerGoalsUseCase @Inject constructor(
    private val repository: CareerGoalRepository
) {
    suspend fun getAvailableRoles(): List<String> = repository.getAvailableRoles()
    suspend fun getDefaultJobDescription(): String = repository.getDefaultJobDescription()
}
