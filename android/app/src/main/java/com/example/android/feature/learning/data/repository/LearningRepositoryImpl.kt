package com.example.android.feature.learning.data.repository

import com.example.android.feature.learning.data.remote.LearningApi
import com.example.android.feature.learning.domain.model.Course
import com.example.android.feature.learning.domain.model.Enrollment
import com.example.android.feature.learning.domain.model.LearningResource
import com.example.android.feature.learning.domain.repository.LearningRepository
import javax.inject.Inject

class LearningRepositoryImpl @Inject constructor(
    private val api: LearningApi
) : LearningRepository {
    override suspend fun getCourses(): List<Course> = emptyList()
    override suspend fun enroll(courseId: String): Enrollment = Enrollment()
    override suspend fun getResource(id: String): LearningResource = LearningResource()
}
