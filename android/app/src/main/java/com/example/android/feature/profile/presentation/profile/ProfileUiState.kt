package com.example.android.feature.profile.presentation.profile

import androidx.compose.runtime.Immutable
import com.example.android.feature.profile.domain.model.StudentProfile

@Immutable
data class ProfileUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val profile: StudentProfile? = null
)
