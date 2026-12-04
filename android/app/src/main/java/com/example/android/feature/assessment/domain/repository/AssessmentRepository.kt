package com.example.android.feature.assessment.domain.repository

import com.example.android.feature.assessment.domain.model.Assessment
import com.example.android.feature.assessment.domain.model.Attempt
import com.example.android.feature.assessment.domain.model.Score

interface AssessmentRepository {
    suspend fun getAssessments(): List<Assessment>
    suspend fun startAttempt(assessmentId: String): Attempt
    suspend fun submitAttempt(attemptId: String): Score
}
