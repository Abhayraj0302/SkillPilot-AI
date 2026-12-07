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
    override suspend fun getAvailableRoles(): List<String> = listOf(
        "Machine Learning Engineer",
        "Android Developer",
        "Data Analyst",
        "Backend Developer",
        "Frontend Engineer",
        "Fullstack Developer"
    )
    override suspend fun getDefaultJobDescription(): String =
        "ML Intern NovaTech\n\nPython, pandas and SQL. Understanding of statistics and model evaluation. Build reproducible ML pipelines."
}
