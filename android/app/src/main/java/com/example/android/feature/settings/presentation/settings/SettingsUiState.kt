package com.example.android.feature.settings.presentation.settings

data class SettingsUiState(
    val isJobAlertsEnabled: Boolean = true,
    val isRoadmapRemindersEnabled: Boolean = true,
    val isAssessmentAlertsEnabled: Boolean = true,
    val isAiPersonalizationEnabled: Boolean = true,
    val isAutoSyncEnabled: Boolean = true,
    val isDarkMode: Boolean = false,
    val isCompactMode: Boolean = false,
    val isHapticsEnabled: Boolean = true,
    val isDownloadOverWifiOnly: Boolean = true,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val cacheCleared: Boolean = false
)
