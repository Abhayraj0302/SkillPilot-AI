package com.example.android.feature.onboarding.presentation.profilesetup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.core.datastore.UserPrefs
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
class ProfileSetupViewModel @Inject constructor(
    private val userPrefs: UserPrefs,
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileSetupUiState())
    val uiState: StateFlow<ProfileSetupUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val profile = getProfileUseCase()
                if (profile.fullName.isNotBlank()) {
                    _uiState.update { state ->
                        state.copy(
                            fullName = profile.fullName,
                            college = profile.college.ifBlank { state.college },
                            branch = profile.branch.ifBlank { state.branch },
                            semester = profile.semester.ifBlank { state.semester },
                            targetRole = profile.targetRole.ifBlank { state.targetRole }
                        )
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            } finally {
                _uiState.update { it.copy(isPrefilling = false) }
            }
        }
    }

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

    fun onSemesterSelected(semester: String) {
        _uiState.update { currentState ->
            currentState.copy(semester = semester)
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
            try {
                val currentState = _uiState.value
                val finalRole = if (currentState.targetRole == "Other") {
                    currentState.customTargetRole.ifBlank { "Other" }
                } else {
                    currentState.targetRole
                }
                val existing = try { getProfileUseCase() } catch (_: Exception) { StudentProfile() }
                val updated = existing.copy(
                    fullName = currentState.fullName.ifBlank { existing.fullName },
                    college = currentState.college,
                    branch = currentState.branch,
                    semester = currentState.semester,
                    targetRole = finalRole
                )
                updateProfileUseCase(updated)
            } catch (_: Exception) {}

            userPrefs.setOnboardingDone(true)
            _uiState.update { currentState -> currentState.copy(isLoading = false) }
            onSuccess()
        }
    }
}
