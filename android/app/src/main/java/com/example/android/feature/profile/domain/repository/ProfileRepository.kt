package com.example.android.feature.profile.domain.repository

import com.example.android.feature.profile.domain.model.AcademicRecord
import com.example.android.feature.profile.domain.model.StudentProfile

interface ProfileRepository {
    suspend fun getProfile(): StudentProfile
    suspend fun updateProfile(profile: StudentProfile)
    suspend fun updateAcademicRecord(record: AcademicRecord)
}
