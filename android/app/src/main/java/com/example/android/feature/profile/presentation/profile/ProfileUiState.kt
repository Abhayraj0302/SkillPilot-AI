package com.example.android.feature.profile.presentation.profile

import androidx.compose.runtime.Immutable
import com.example.android.feature.profile.domain.model.StudentProfile

@Immutable
data class ProfileUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isStale: Boolean = false,
    val isPendingSync: Boolean = false,
    val isSyncFailed: Boolean = false,
    val errorMessage: String? = null,
    val refreshErrorMessage: String? = null,
    val profile: StudentProfile? = null
)
