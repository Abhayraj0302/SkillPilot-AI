package com.example.android.feature.onboarding.presentation.profilesetup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.core.datastore.UserPrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileSetupViewModel @Inject constructor(
    private val userPrefs: UserPrefs
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileSetupUiState())
    val uiState: StateFlow<ProfileSetupUiState> = _uiState.asStateFlow()

    fun onFullNameChanged(fullName: String) {
        _uiState.update { currentState ->
            currentState.copy(fullName = fullName)
        }
    }

    fun onCollegeSelected(college: String) {
        _uiState.update { currentState ->
            currentState.copy(college = college)
        }
    }

    fun onBranchSelected(branch: String) {
        _uiState.update { currentState ->
            currentState.copy(branch = branch)
        }
    }

    fun onYearOfStudySelected(yearOfStudy: String) {
        _uiState.update { currentState ->
            currentState.copy(yearOfStudy = yearOfStudy)
        }
    }

    fun onTargetRoleSelected(targetRole: String) {
        _uiState.update { currentState ->
            currentState.copy(targetRole = targetRole)
        }
    }

    fun onCustomTargetRoleChanged(customTargetRole: String) {
        _uiState.update { currentState ->
            currentState.copy(customTargetRole = customTargetRole)
        }
    }

    fun saveProfile(onSuccess: () -> Unit) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { currentState -> currentState.copy(isLoading = true) }
            // TODO: Persist profile data through OnboardingRepository once the backend API exists
            userPrefs.setOnboardingDone(true)
            _uiState.update { currentState -> currentState.copy(isLoading = false) }
            onSuccess()
        }
    }
}
