package com.example.android.feature.profile.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.core.datastore.TokenManager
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        observeProfile()
        loadProfile()
        observeStoredUserDetails()
    }

    private fun observeProfile() {
        viewModelScope.launch {
            getProfileUseCase.observeProfile().collect { studentProfile ->
                if (studentProfile != null) {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = null,
                            profile = studentProfile
                        )
                    }
                }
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
        val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        val currentDateFormatted = "Uploaded ${dateFormat.format(Date())}"

        viewModelScope.launch {
            val currentProfile = _uiState.value.profile ?: StudentProfile()
            val updatedProfile = currentProfile.copy(
                resumeFileName = fileName,
                resumeUploadedDate = currentDateFormatted,
                resumeUri = fileUri,
                isResumeVerified = true
            )
            try {
                updateProfileUseCase(updatedProfile)
            } catch (_: Exception) {}
            _uiState.update { currentState ->
                currentState.copy(profile = updatedProfile)
            }
        }
    }

    private fun observeStoredUserDetails() {
        viewModelScope.launch {
            tokenManager.userFullName.collect { storedName ->
                if (!storedName.isNullOrBlank()) {
                    _uiState.update { currentState ->
                        val currentProfile = currentState.profile
                        if (currentProfile != null) {
                            val updatedProfile = currentProfile.copy(fullName = storedName)
                            currentState.copy(profile = updatedProfile)
                        } else currentState
                    }
                }
            }
        }

        viewModelScope.launch {
            tokenManager.userEmail.collect { storedEmail ->
                if (!storedEmail.isNullOrBlank()) {
                    _uiState.update { currentState ->
                        val currentProfile = currentState.profile
                        if (currentProfile != null) {
                            currentState.copy(profile = currentProfile.copy(email = storedEmail))
                        } else currentState
                    }
                }
            }
        }
    }
}
