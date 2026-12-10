package com.example.android.feature.settings.presentation.privacy

data class PrivacyUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val accountDeleted: Boolean = false,
    val localDataPurged: Boolean = true
)
