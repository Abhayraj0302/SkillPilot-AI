package com.example.android.feature.profile.presentation.editprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
class EditProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val profile = getProfileUseCase()
                val isRoleInOptions = profile.targetRole in _uiState.value.roleOptions
                val selectedTargetRole = when {
                    profile.targetRole.isEmpty() -> ""
                    isRoleInOptions -> profile.targetRole
                    else -> "Other"
                }
                val customRole = if (!isRoleInOptions && profile.targetRole.isNotEmpty()) profile.targetRole else ""

                val semesterOptions = _uiState.value.yearOptions
                val mappedSemester = when {
                    profile.yearOfStudy in semesterOptions -> profile.yearOfStudy
                    profile.yearOfStudy.contains("Semester", ignoreCase = true) -> {
                        val num = Regex("\\d+").find(profile.yearOfStudy)?.value
                        if (num != null && num.toIntOrNull() in 1..8) "Semester $num" else profile.yearOfStudy
                    }
                    else -> profile.yearOfStudy
                }

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        fullName = profile.fullName,
                        email = profile.email,
                        college = profile.college,
                        branch = profile.branch,
                        yearOfStudy = mappedSemester,
                        cgpa = profile.cgpa,
                        targetRole = selectedTargetRole,
                        customTargetRole = customRole,
                        originalProfile = profile
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = "Failed to load profile details: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun onFullNameChanged(fullName: String) {
        _uiState.update { it.copy(fullName = fullName, errorMessage = null) }
    }

    fun onEmailChanged(email: String) {
        // Email is read-only in Edit Profile screen
    }

    fun onCollegeSelected(college: String) {
        _uiState.update { it.copy(college = college) }
    }

    fun onBranchSelected(branch: String) {
        _uiState.update { it.copy(branch = branch) }
    }

    fun onYearOfStudySelected(yearOfStudy: String) {
        _uiState.update { it.copy(yearOfStudy = yearOfStudy) }
    }

    fun onCgpaChanged(cgpa: String) {
        _uiState.update { it.copy(cgpa = cgpa) }
    }

    fun onTargetRoleSelected(targetRole: String) {
        _uiState.update { it.copy(targetRole = targetRole) }
    }

    fun onCustomTargetRoleChanged(customTargetRole: String) {
        _uiState.update { it.copy(customTargetRole = customTargetRole) }
    }

    fun saveProfile(onSuccess: () -> Unit) {
        val currentState = _uiState.value
        if (currentState.isSaving) return

        if (currentState.fullName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Full Name cannot be empty") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                val finalTargetRole = if (currentState.targetRole == "Other") {
                    currentState.customTargetRole.ifBlank { "Other" }
                } else {
                    currentState.targetRole
                }

                val original = currentState.originalProfile ?: StudentProfile()
                val updatedProfile = original.copy(
                    fullName = currentState.fullName.trim(),
                    email = original.email.ifBlank { currentState.email.trim() },
                    college = currentState.college,
                    branch = currentState.branch,
                    yearOfStudy = currentState.yearOfStudy,
                    cgpa = original.cgpa,
                    targetRole = finalTargetRole,
                    resumeFileName = if (original.resumeFileName.isNotEmpty()) {
                        original.resumeFileName
                    } else {
                        "${currentState.fullName.trim().replace(" ", "_")}_Resume.pdf"
                    }
                )

                updateProfileUseCase(updatedProfile)
                _uiState.update { it.copy(isSaving = false, isSuccess = true) }
                onSuccess()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "Failed to update profile: ${e.localizedMessage}"
                    )
                }
            }
        }
    }
}
