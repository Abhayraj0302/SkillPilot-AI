package com.example.android.feature.profile.data.mapper

import com.example.android.feature.profile.data.local.ProfileEntity
import com.example.android.feature.profile.domain.model.StudentProfile
import javax.inject.Inject

class ProfileMapper @Inject constructor() {
    fun toEntity(profile: StudentProfile): ProfileEntity {
        return ProfileEntity(
            id = profile.id.ifBlank { "1" },
            fullName = profile.fullName,
            email = profile.email,
            college = profile.college,
            branch = profile.branch,
            yearOfStudy = profile.yearOfStudy,
            cgpa = profile.cgpa,
            targetRole = profile.targetRole,
            resumeFileName = profile.resumeFileName,
            resumeUploadedDate = profile.resumeUploadedDate,
            isResumeVerified = profile.isResumeVerified,
            resumeUri = profile.resumeUri
        )
    }

    fun toDomain(entity: ProfileEntity): StudentProfile {
        return StudentProfile(
            id = entity.id,
            fullName = entity.fullName,
            email = entity.email,
            college = entity.college,
            branch = entity.branch,
            yearOfStudy = entity.yearOfStudy,
            cgpa = entity.cgpa,
            targetRole = entity.targetRole,
            resumeFileName = entity.resumeFileName,
            resumeUploadedDate = entity.resumeUploadedDate,
            isResumeVerified = entity.isResumeVerified,
            resumeUri = entity.resumeUri
        )
    }
}
