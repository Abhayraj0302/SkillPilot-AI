package com.example.android.feature.onboarding.presentation.profilesetup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.core.datastore.UserPrefs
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
class ProfileSetupViewModel @Inject constructor(
    private val userPrefs: UserPrefs,
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileSetupUiState())
    val uiState: StateFlow<ProfileSetupUiState> = _uiState.asStateFlow()
    private var originalProfile: StudentProfile? = null
    private var formStartState: ProfileSetupUiState? = null

    init {
        viewModelScope.launch {
            try {
                val profile = getProfileUseCase()
                originalProfile = profile
                if (profile.fullName.isNotBlank()) {
                    _uiState.update { state -> state.withProfileDefaults(profile) }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { it.copy(errorMessage = "Could not load profile details.") }
            } finally {
                formStartState = _uiState.value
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
                val original = originalProfile ?: getProfileUseCase()
                val baseline = formStartState ?: currentState
                val finalRole = if (currentState.targetRole == "Other") {
                    currentState.customTargetRole.ifBlank { "Other" }
                } else {
                    currentState.targetRole
                }
                val fields = buildMap {
                    val fullName = currentState.fullName.trim().ifBlank { original.fullName }
                    if (fullName != baseline.fullName && fullName != original.fullName) put("fullName", fullName)
                    if (currentState.college != baseline.college && currentState.college != original.college) {
                        put("college", currentState.college)
                    }
                    if (currentState.branch != baseline.branch && currentState.branch != original.branch) {
                        put("branch", currentState.branch)
                    }
                    if (currentState.semester != baseline.semester && currentState.semester != original.semester) {
                        put("yearOfStudy", currentState.semester)
                    }
                    if (finalRole != baseline.targetRole && finalRole != original.targetRole) {
                        put("targetRole", finalRole)
                    }
                }
                if (fields.isNotEmpty()) updateProfileUseCase(ProfilePatch(fields))
                userPrefs.setOnboardingDone(true)
                onSuccess()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { it.copy(errorMessage = "Could not save profile details.") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }

        }
    }

    private fun ProfileSetupUiState.withProfileDefaults(profile: StudentProfile): ProfileSetupUiState = copy(
        fullName = profile.fullName,
        college = profile.college.ifBlank { college },
        branch = profile.branch.ifBlank { branch },
        semester = profile.semester.ifBlank { semester },
        targetRole = profile.targetRole.ifBlank { targetRole }
    )
}
