package com.example.android.feature.profile.presentation.editprofile

import com.example.android.feature.profile.domain.model.StudentProfile

data class EditProfileUiState(
    val fullName: String = "",
    val email: String = "",
    val bio: String = "",
    val phone: String = "",
    val linkedinUrl: String = "",
    val githubUrl: String = "",
    val portfolioUrl: String = "",
    val skillsText: String = "",
    val targetRole: String = "",
    val customTargetRole: String = "",
    val roleOptions: List<String> = listOf(
        "ML Engineer",
        "Data Analyst",
        "Software Engineer",
        "Data Scientist",
        "Frontend Developer",
        "Backend Developer",
        "Full Stack Developer",
        "DevOps Engineer",
        "Android Developer",
        "Cloud Engineer",
        "Product Manager",
        "UI/UX Designer",
        "Cybersecurity Analyst",
        "Other"
    ),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isStale: Boolean = false,
    val isPendingSync: Boolean = false,
    val isSyncFailed: Boolean = false,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val refreshErrorMessage: String? = null,
    val originalProfile: StudentProfile? = null
)
