package com.example.android.feature.profile.domain.model

data class StudentProfile(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val college: String = "",
    val branch: String = "",
    val yearOfStudy: String = "",
    val cgpa: String = "",
    val targetRole: String = "",
    val resumeFileName: String = "",
    val resumeUploadedDate: String = "",
    val isResumeVerified: Boolean = false,
    val resumeUri: String? = null
)
