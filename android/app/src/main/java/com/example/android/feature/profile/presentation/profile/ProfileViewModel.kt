package com.example.android.feature.profile.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.feature.profile.domain.model.CacheFreshness
import com.example.android.feature.profile.domain.model.ProfileSyncStatus
import com.example.android.feature.profile.domain.model.ProfilePatch
import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.domain.usecase.GetProfileUseCase
import com.example.android.feature.profile.domain.usecase.UpdateProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    private var refreshInProgress = false

    init {
        observeProfile()
        loadProfile()
    }

    private fun observeProfile() {
        viewModelScope.launch {
            getProfileUseCase.observeProfileSnapshot().collect { snapshot ->
                if (snapshot == null) {
                    val hadProfile = _uiState.value.profile != null
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = currentState.isLoading && !hadProfile,
                            isRefreshing = false,
                            isStale = false,
                            isPendingSync = false,
                            isSyncFailed = false,
                            errorMessage = null,
                            refreshErrorMessage = null,
                            profile = null
                        )
                    }
                    return@collect
                }

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        isStale = snapshot.freshness == CacheFreshness.STALE,
                        isPendingSync = snapshot.syncStatus == ProfileSyncStatus.PENDING,
                        isSyncFailed = snapshot.syncStatus == ProfileSyncStatus.FAILED,
                        errorMessage = null,
                        profile = snapshot.profile
                    )
                }
                if (snapshot.freshness == CacheFreshness.STALE) refreshProfile()
            }
        }
    }

    private fun refreshProfile(force: Boolean = false) {
        if (refreshInProgress) return
        refreshInProgress = true
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, refreshErrorMessage = null) }
            try {
                getProfileUseCase.refreshProfile(force)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { it.copy(refreshErrorMessage = "Could not refresh the saved profile.") }
            } finally {
                refreshInProgress = false
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun retryRefresh() {
        refreshProfile(force = true)
    }


    fun retryFailedSync() {
        viewModelScope.launch {
            try {
                getProfileUseCase.retryFailedProfileSync()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { it.copy(refreshErrorMessage = "Could not retry profile synchronization.") }
            }
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = currentState.profile == null,
                    errorMessage = null
                )
            }
            try {
                val studentProfile = getProfileUseCase()
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = null,
                        profile = studentProfile
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) {
                    throw e
                }
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = "Failed to load profile: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun updateResume(fileName: String, fileUri: String? = null) {
        viewModelScope.launch {
            val currentProfile = _uiState.value.profile ?: return@launch
            val patch = ProfilePatch(
                fields = mapOf(
                    "resumeFileName" to fileName,
                    "resumeUri" to fileUri
                )
            )
            try {
                updateProfileUseCase(patch)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { it.copy(errorMessage = "Could not save resume details: ${e.localizedMessage}") }
            }
        }
    }
}
