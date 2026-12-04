package com.example.android.feature.profile.data.repository

import com.example.android.feature.profile.data.local.ProfileDao
import com.example.android.feature.profile.data.remote.ProfileApi
import com.example.android.feature.profile.domain.model.AcademicRecord
import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val api: ProfileApi,
    private val dao: ProfileDao
) : ProfileRepository {

    override suspend fun getProfile(): StudentProfile = StudentProfile()
    override suspend fun updateProfile(profile: StudentProfile) {}
    override suspend fun updateAcademicRecord(record: AcademicRecord) {}
}
