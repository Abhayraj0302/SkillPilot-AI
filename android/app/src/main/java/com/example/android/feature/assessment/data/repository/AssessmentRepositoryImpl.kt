package com.example.android.feature.assessment.data.repository

import com.example.android.feature.assessment.data.remote.AssessmentApi
import com.example.android.feature.assessment.domain.model.Assessment
import com.example.android.feature.assessment.domain.model.Attempt
import com.example.android.feature.assessment.domain.model.Score
import com.example.android.feature.assessment.domain.repository.AssessmentRepository
import javax.inject.Inject

class AssessmentRepositoryImpl @Inject constructor(
    private val api: AssessmentApi
) : AssessmentRepository {
    override suspend fun getAssessments(): List<Assessment> = emptyList()
    override suspend fun startAttempt(assessmentId: String): Attempt = Attempt()
    override suspend fun submitAttempt(attemptId: String): Score = Score()
}
