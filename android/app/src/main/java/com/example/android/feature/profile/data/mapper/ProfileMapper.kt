package com.example.android.feature.profile.data.mapper

import com.example.android.feature.profile.data.local.ProfileEntity
import com.example.android.feature.profile.data.remote.dto.ProfileMetadataDto
import com.example.android.feature.profile.data.remote.dto.ProfileUpdateRequestDto
import com.example.android.feature.profile.data.remote.dto.StudentProfileDto
import com.example.android.feature.profile.domain.model.StudentProfile
import javax.inject.Inject

class ProfileMapper @Inject constructor() {
    fun toEntity(profile: StudentProfile): ProfileEntity {
        return ProfileEntity(
            id = profile.id.ifBlank { "1" },
            fullName = profile.fullName,
            email = profile.email,
            bio = profile.bio,
            phone = profile.phone,
            linkedinUrl = profile.linkedinUrl,
            githubUrl = profile.githubUrl,
            portfolioUrl = profile.portfolioUrl,
            skills = profile.skills,
            college = profile.college,
            branch = profile.branch,
            semester = profile.semester,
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
            bio = entity.bio,
            phone = entity.phone,
            linkedinUrl = entity.linkedinUrl,
            githubUrl = entity.githubUrl,
            portfolioUrl = entity.portfolioUrl,
            skills = entity.skills,
            college = entity.college,
            branch = entity.branch,
            semester = entity.semester,
            cgpa = entity.cgpa,
            targetRole = entity.targetRole,
            resumeFileName = entity.resumeFileName,
            resumeUploadedDate = entity.resumeUploadedDate,
            isResumeVerified = entity.isResumeVerified,
            resumeUri = entity.resumeUri
        )
    }

    fun toUpdateRequest(profile: StudentProfile): ProfileUpdateRequestDto {
        return ProfileUpdateRequestDto(
            metadata = ProfileMetadataDto(
                bio = profile.bio,
                phone = profile.phone,
                linkedinUrl = profile.linkedinUrl,
                githubUrl = profile.githubUrl,
                portfolioUrl = profile.portfolioUrl,
                skills = profile.skills,
                college = profile.college,
                branch = profile.branch,
                semester = profile.semester,
                cgpa = profile.cgpa,
                targetRole = profile.targetRole,
                resumeFileName = profile.resumeFileName,
                resumeUploadedDate = profile.resumeUploadedDate,
                isResumeVerified = profile.isResumeVerified
            )
        )
    }

    fun toDomain(dto: StudentProfileDto): StudentProfile {
        return StudentProfile(
            id = dto.id,
            fullName = dto.fullName,
            email = dto.email,
            bio = dto.metadata.bio.orEmpty(),
            phone = dto.metadata.phone.orEmpty(),
            linkedinUrl = dto.metadata.linkedinUrl.orEmpty(),
            githubUrl = dto.metadata.githubUrl.orEmpty(),
            portfolioUrl = dto.metadata.portfolioUrl.orEmpty(),
            skills = dto.metadata.skills.orEmpty(),
            college = dto.metadata.college.orEmpty(),
            branch = dto.metadata.branch.orEmpty(),
            semester = dto.metadata.semester.orEmpty(),
            cgpa = dto.metadata.cgpa.orEmpty(),
            targetRole = dto.metadata.targetRole.orEmpty(),
            resumeFileName = dto.metadata.resumeFileName.orEmpty(),
            resumeUploadedDate = dto.metadata.resumeUploadedDate.orEmpty(),
            isResumeVerified = dto.metadata.isResumeVerified ?: false
        )
    }
}
