package com.example.android.feature.profile.data.repository

import com.example.android.core.datastore.TokenManager
import com.example.android.feature.profile.data.local.ProfileDao
import com.example.android.feature.profile.data.mapper.ProfileMapper
import com.example.android.feature.profile.data.remote.ProfileApi
import com.example.android.feature.profile.domain.model.AcademicRecord
import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val api: ProfileApi,
    private val dao: ProfileDao,
    private val tokenManager: TokenManager,
    private val mapper: ProfileMapper
) : ProfileRepository {

    override suspend fun getProfile(): StudentProfile = withContext(Dispatchers.IO) {
        val storedId = tokenManager.userId.firstOrNull()?.takeIf { it.isNotBlank() } ?: "1"
        val existingEntity = dao.getProfileEntity(storedId) ?: dao.getProfileEntity("1")

        if (existingEntity != null) {
            return@withContext mapper.toDomain(existingEntity)
        }

        val storedName = tokenManager.userFullName.firstOrNull()?.takeIf { it.isNotBlank() }
        val storedEmail = tokenManager.userEmail.firstOrNull()?.takeIf { it.isNotBlank() }

        val name = storedName ?: "Aarav Sharma"
        val email = storedEmail ?: "aarav.sharma@college.edu"
        val id = storedId
        val formattedResume = "${name.replace(" ", "_")}_Resume.pdf"

        val profile = StudentProfile(
            id = id,
            fullName = name,
            email = email,
            college = "Indian Institute of Technology",
            branch = "Artificial Intelligence & ML",
            yearOfStudy = "2nd Year • Semester 4",
            cgpa = "8.8 / 10.0",
            targetRole = "ML Engineer",
            resumeFileName = formattedResume,
            resumeUploadedDate = "Uploaded Dec 4, 2026",
            isResumeVerified = true
        )
        dao.insertProfile(mapper.toEntity(profile))
        profile
    }

    override suspend fun updateProfile(profile: StudentProfile) = withContext(Dispatchers.IO) {
        dao.insertProfile(mapper.toEntity(profile))
        tokenManager.saveUser(profile.id, profile.email, profile.fullName)
    }

    override suspend fun updateAcademicRecord(record: AcademicRecord) = withContext(Dispatchers.IO) {
        val current = getProfile()
        val updated = current.copy(
            college = record.college.ifBlank { current.college },
            branch = record.branch.ifBlank { current.branch },
            yearOfStudy = record.semester.ifBlank { current.yearOfStudy }
        )
        updateProfile(updated)
    }
}
