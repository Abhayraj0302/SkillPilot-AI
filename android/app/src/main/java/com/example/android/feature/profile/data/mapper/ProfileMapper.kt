package com.example.android.feature.profile.data.mapper

import com.example.android.feature.profile.data.local.ProfileEntity
import com.example.android.feature.profile.data.remote.dto.StudentProfileDto
import com.example.android.feature.profile.domain.model.StudentProfile
import javax.inject.Inject

class ProfileMapper @Inject constructor() {
    fun toEntity(profile: StudentProfile): ProfileEntity {
        require(profile.id.isNotBlank()) { "Profile ID must not be blank" }
        return ProfileEntity(
            id = profile.id,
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
            degree = profile.degree,
            graduationYear = profile.graduationYear,
            cgpa = profile.cgpa,
            targetRole = profile.targetRole,
            resumeFileName = profile.resumeFileName,
            resumeUri = profile.resumeUri,
            etag = profile.etag,
            lastPulledAt = profile.lastPulledAt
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
            degree = entity.degree,
            graduationYear = entity.graduationYear,
            cgpa = entity.cgpa,
            targetRole = entity.targetRole,
            resumeFileName = entity.resumeFileName,
            resumeUri = entity.resumeUri,
            etag = entity.etag,
            lastPulledAt = entity.lastPulledAt
        )
    }

    fun toDomain(dto: StudentProfileDto): StudentProfile {
        return StudentProfile(
            id = dto.id,
            fullName = dto.fullName,
            email = dto.email,
            bio = dto.bio.orEmpty(),
            phone = dto.phone.orEmpty(),
            linkedinUrl = dto.linkedinUrl.orEmpty(),
            githubUrl = dto.githubUrl.orEmpty(),
            portfolioUrl = dto.portfolioUrl.orEmpty(),
            skills = dto.skills,
            college = dto.college.orEmpty(),
            branch = dto.branch.orEmpty(),
            semester = dto.yearOfStudy.orEmpty(),
            degree = dto.degree.orEmpty(),
            graduationYear = dto.graduationYear.orEmpty(),
            cgpa = dto.cgpa.orEmpty(),
            targetRole = dto.targetRole.orEmpty()
        )
    }
}
