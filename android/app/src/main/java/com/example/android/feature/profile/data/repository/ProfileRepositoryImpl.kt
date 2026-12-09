package com.example.android.feature.profile.data.repository

import com.example.android.core.datastore.TokenManager
import com.example.android.core.network.unwrapOrThrow
import com.example.android.feature.profile.data.local.ProfileDao
import com.example.android.feature.profile.data.mapper.ProfileMapper
import com.example.android.feature.profile.data.remote.ProfileApi
import com.example.android.feature.profile.domain.model.AcademicRecord
import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val api: ProfileApi,
    private val dao: ProfileDao,
    private val tokenManager: TokenManager,
    private val mapper: ProfileMapper
) : ProfileRepository {

    override fun observeProfile(): Flow<StudentProfile?> = flow {
        val profileId = tokenManager.userId.firstOrNull()?.takeIf { it.isNotBlank() } ?: "1"
        emitAll(dao.getProfile(profileId).map { it?.let(mapper::toDomain) })
    }

    override suspend fun getProfile(): StudentProfile = withContext(Dispatchers.IO) {
        val storedId = tokenManager.userId.firstOrNull()?.takeIf { it.isNotBlank() } ?: "1"

        val remoteProfile = try {
            mapper.toDomain(api.getProfile().unwrapOrThrow())
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }

        if (remoteProfile != null) {
            val localEntity = dao.getProfileEntity(remoteProfile.id)
                ?: dao.getProfileEntity(storedId)
                ?: dao.getProfileEntity("1")
            val localProfile = localEntity?.let(mapper::toDomain)

            if (localProfile != null && localProfile.hasMetadata() && !remoteProfile.hasMetadata()) {
                val profileToSync = remoteProfile.copy(
                    bio = localProfile.bio,
                    phone = localProfile.phone,
                    linkedinUrl = localProfile.linkedinUrl,
                    githubUrl = localProfile.githubUrl,
                    portfolioUrl = localProfile.portfolioUrl,
                    skills = localProfile.skills,
                    college = localProfile.college,
                    branch = localProfile.branch,
                    semester = localProfile.semester,
                    cgpa = localProfile.cgpa,
                    targetRole = localProfile.targetRole,
                    resumeFileName = localProfile.resumeFileName,
                    resumeUploadedDate = localProfile.resumeUploadedDate,
                    isResumeVerified = localProfile.isResumeVerified,
                    resumeUri = localProfile.resumeUri
                )
                api.updateProfile(mapper.toUpdateRequest(profileToSync)).unwrapOrThrow()
                dao.insertProfile(mapper.toEntity(profileToSync))
                return@withContext profileToSync
            }

            dao.insertProfile(mapper.toEntity(remoteProfile))
            return@withContext remoteProfile
        }

        val existingEntity = dao.getProfileEntity(storedId) ?: dao.getProfileEntity("1")

        if (existingEntity != null) {
            return@withContext mapper.toDomain(existingEntity)
        }

        val storedName = tokenManager.userFullName.firstOrNull()?.takeIf { it.isNotBlank() }
        val storedEmail = tokenManager.userEmail.firstOrNull()?.takeIf { it.isNotBlank() }

        val profile = StudentProfile(
            id = storedId,
            fullName = storedName.orEmpty(),
            email = storedEmail.orEmpty()
        )
        dao.insertProfile(mapper.toEntity(profile))
        profile
    }

    override suspend fun updateProfile(profile: StudentProfile): Unit = withContext(Dispatchers.IO) {
        dao.insertProfile(mapper.toEntity(profile))
        tokenManager.saveUser(profile.id, profile.email, profile.fullName)
        api.updateProfile(mapper.toUpdateRequest(profile)).unwrapOrThrow()
    }

    override suspend fun updateAcademicRecord(record: AcademicRecord): Unit = withContext(Dispatchers.IO) {
        val current = getProfile()
        val updated = current.copy(
            college = record.college.ifBlank { current.college },
            branch = record.branch.ifBlank { current.branch },
            semester = record.semester.ifBlank { current.semester }
        )
        updateProfile(updated)
    }

    private fun StudentProfile.hasMetadata(): Boolean =
        bio.isNotBlank() ||
            phone.isNotBlank() ||
            linkedinUrl.isNotBlank() ||
            githubUrl.isNotBlank() ||
            portfolioUrl.isNotBlank() ||
            skills.isNotEmpty() ||
            college.isNotBlank() ||
            branch.isNotBlank() ||
            semester.isNotBlank() ||
            cgpa.isNotBlank() ||
            targetRole.isNotBlank() ||
            resumeFileName.isNotBlank() ||
            resumeUploadedDate.isNotBlank() ||
            isResumeVerified
}
