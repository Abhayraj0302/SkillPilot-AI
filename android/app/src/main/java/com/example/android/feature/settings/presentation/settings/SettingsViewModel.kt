package com.example.android.feature.settings.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun toggleJobAlerts() {
        _uiState.update { it.copy(isJobAlertsEnabled = !it.isJobAlertsEnabled) }
    }

    fun toggleRoadmapReminders() {
        _uiState.update { it.copy(isRoadmapRemindersEnabled = !it.isRoadmapRemindersEnabled) }
    }

    fun toggleAssessmentAlerts() {
        _uiState.update { it.copy(isAssessmentAlertsEnabled = !it.isAssessmentAlertsEnabled) }
    }

    fun toggleAiPersonalization() {
        _uiState.update { it.copy(isAiPersonalizationEnabled = !it.isAiPersonalizationEnabled) }
    }

    fun toggleAutoSync() {
        _uiState.update { it.copy(isAutoSyncEnabled = !it.isAutoSyncEnabled) }
    }

    fun toggleDarkMode() {
        _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
    }

    fun toggleCompactMode() {
        _uiState.update { it.copy(isCompactMode = !it.isCompactMode) }
    }

    fun toggleHaptics() {
        _uiState.update { it.copy(isHapticsEnabled = !it.isHapticsEnabled) }
    }

    fun toggleDownloadOverWifiOnly() {
        _uiState.update { it.copy(isDownloadOverWifiOnly = !it.isDownloadOverWifiOnly) }
    }

    fun clearAppCache(onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            delay(600)
            _uiState.update { it.copy(isSaving = false, cacheCleared = true) }
            onComplete()
        }
    }
}
