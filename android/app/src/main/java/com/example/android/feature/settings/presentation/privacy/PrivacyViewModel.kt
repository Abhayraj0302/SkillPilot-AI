package com.example.android.feature.settings.presentation.privacy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.feature.settings.domain.usecase.DeleteDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PrivacyViewModel @Inject constructor(
    private val deleteDataUseCase: DeleteDataUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(PrivacyUiState())
    val uiState: StateFlow<PrivacyUiState> = _uiState.asStateFlow()

    fun toggleBiometricLock() {
        _uiState.update { it.copy(isBiometricLockEnabled = !it.isBiometricLockEnabled) }
    }

    fun toggleTwoFactorAuth() {
        _uiState.update { it.copy(isTwoFactorAuthEnabled = !it.isTwoFactorAuthEnabled) }
    }

    fun toggleCrashReporting() {
        _uiState.update { it.copy(isCrashReportingEnabled = !it.isCrashReportingEnabled) }
    }

    fun togglePersonalizedRecommendations() {
        _uiState.update { it.copy(isPersonalizedRecommendationsEnabled = !it.isPersonalizedRecommendationsEnabled) }
    }

    fun requestDataExport(onComplete: () -> Unit) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(800)
            _uiState.update { it.copy(isLoading = false, isDataExportRequested = true) }
            onComplete()
        }
    }

    fun deleteAccount() {
        if (_uiState.value.isLoading || _uiState.value.accountDeleted) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = deleteDataUseCase()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        accountDeleted = true,
                        localDataPurged = result.localDataPurged
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.localizedMessage ?: "Account deletion failed. Please try again."
                    )
                }
            }
        }
    }
}
