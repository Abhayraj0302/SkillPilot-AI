package com.example.android.feature.profile.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class StudentProfileDto(
    @SerialName("id") val id: String = "",
    @SerialName("fullName") val fullName: String = "",
    @SerialName("email") val email: String = "",
    @SerialName("bio") val bio: String? = null,
    @SerialName("phone") val phone: String? = null,
    @SerialName("linkedinUrl") val linkedinUrl: String? = null,
    @SerialName("githubUrl") val githubUrl: String? = null,
    @SerialName("portfolioUrl") val portfolioUrl: String? = null,
    @SerialName("skills") val skills: List<String> = emptyList(),
    @SerialName("college") val college: String? = null,
    @SerialName("branch") val branch: String? = null,
    @SerialName("yearOfStudy") val yearOfStudy: String? = null,
    @SerialName("degree") val degree: String? = null,
    @SerialName("graduationYear") val graduationYear: String? = null,
    @SerialName("cgpa") val cgpa: String? = null,
    @SerialName("targetRole") val targetRole: String? = null,
    @SerialName("updatedAt") val updatedAt: String = ""
)

@Serializable
data class ProfileUpdateRequestDto(
    @SerialName("set") val set: Map<String, JsonElement>,
    @SerialName("skills") val skills: ProfileSkillsPatchDto? = null
)

@Serializable
data class ProfileSkillsPatchDto(
    @SerialName("add") val add: List<String> = emptyList(),
    @SerialName("remove") val remove: List<String> = emptyList()
)
