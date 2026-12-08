package com.example.android.feature.resume.presentation.resume

import com.example.android.feature.profile.domain.model.StudentProfile

data class ResumeUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val profile: StudentProfile? = null
)
