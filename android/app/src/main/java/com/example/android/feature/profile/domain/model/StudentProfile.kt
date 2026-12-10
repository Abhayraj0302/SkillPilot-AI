package com.example.android.feature.profile.domain.model

data class StudentProfile(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val bio: String = "",
    val phone: String = "",
    val linkedinUrl: String = "",
    val githubUrl: String = "",
    val portfolioUrl: String = "",
    val skills: List<String> = emptyList(),
    val college: String = "",
    val branch: String = "",
    val semester: String = "",
    val degree: String = "",
    val graduationYear: String = "",
    val cgpa: String = "",
    val targetRole: String = "",
    val resumeFileName: String = "",
    val resumeUri: String? = null,
    val etag: String? = null,
    val lastPulledAt: Long? = null
)
