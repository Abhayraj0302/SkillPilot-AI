package com.example.android.feature.profile.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StudentProfileDto(
    @SerialName("id") val id: String = "",
    @SerialName("fullName") val fullName: String = "",
    @SerialName("email") val email: String = "",
    @SerialName("metadata") val metadata: ProfileMetadataDto = ProfileMetadataDto()
)

@Serializable
data class ProfileMetadataDto(
    @SerialName("bio") val bio: String? = null,
    @SerialName("phone") val phone: String? = null,
    @SerialName("linkedinUrl") val linkedinUrl: String? = null,
    @SerialName("githubUrl") val githubUrl: String? = null,
    @SerialName("portfolioUrl") val portfolioUrl: String? = null,
    @SerialName("skills") val skills: List<String>? = null,
    @SerialName("college") val college: String? = null,
    @SerialName("branch") val branch: String? = null,
    @SerialName("yearOfStudy") val semester: String? = null,
    @SerialName("cgpa") val cgpa: String? = null,
    @SerialName("targetRole") val targetRole: String? = null,
    @SerialName("resumeFileName") val resumeFileName: String? = null,
    @SerialName("resumeUploadedDate") val resumeUploadedDate: String? = null,
    @SerialName("isResumeVerified") val isResumeVerified: Boolean? = null
)

@Serializable
data class ProfileUpdateRequestDto(
    @SerialName("metadata") val metadata: ProfileMetadataDto
)
