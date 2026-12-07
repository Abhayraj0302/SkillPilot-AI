package com.example.android.feature.careergoal.domain.repository

import com.example.android.feature.careergoal.domain.model.CareerGoal

interface CareerGoalRepository {
    suspend fun getCareerGoals(): List<CareerGoal>
    suspend fun saveCareerGoal(goal: CareerGoal)
    suspend fun analyzeJobDescription()
    suspend fun getAvailableRoles(): List<String>
    suspend fun getDefaultJobDescription(): String
}
