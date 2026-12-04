package com.example.android.feature.learning.domain.repository

import com.example.android.feature.learning.domain.model.Course
import com.example.android.feature.learning.domain.model.Enrollment
import com.example.android.feature.learning.domain.model.LearningResource

interface LearningRepository {
    suspend fun getCourses(): List<Course>
    suspend fun enroll(courseId: String): Enrollment
    suspend fun getResource(id: String): LearningResource
}
