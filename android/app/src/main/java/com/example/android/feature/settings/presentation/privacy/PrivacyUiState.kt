package com.example.android.feature.settings.presentation.privacy

data class PrivacyUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val accountDeleted: Boolean = false,
    val localDataPurged: Boolean = true,
    val isBiometricLockEnabled: Boolean = false,
    val isTwoFactorAuthEnabled: Boolean = true,
    val isCrashReportingEnabled: Boolean = true,
    val isPersonalizedRecommendationsEnabled: Boolean = true,
    val isDataExportRequested: Boolean = false
)
