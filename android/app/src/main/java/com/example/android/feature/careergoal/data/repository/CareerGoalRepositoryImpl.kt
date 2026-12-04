package com.example.android.feature.careergoal.data.repository

import com.example.android.feature.careergoal.data.remote.CareerGoalApi
import com.example.android.feature.careergoal.domain.model.CareerGoal
import com.example.android.feature.careergoal.domain.repository.CareerGoalRepository
import javax.inject.Inject

class CareerGoalRepositoryImpl @Inject constructor(
    private val api: CareerGoalApi
) : CareerGoalRepository {
    override suspend fun getCareerGoals(): List<CareerGoal> = emptyList()
    override suspend fun saveCareerGoal(goal: CareerGoal) {}
    override suspend fun analyzeJobDescription() {}
}
