package com.example.android.feature.profile.presentation.editprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.domain.usecase.GetProfileUseCase
import com.example.android.feature.profile.domain.usecase.UpdateProfileUseCase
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
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = currentState.originalProfile == null,
                    errorMessage = null
                )
            }
            try {
                val profile = getProfileUseCase()
                val isRoleInOptions = profile.targetRole in _uiState.value.roleOptions
                val selectedTargetRole = when {
                    profile.targetRole.isEmpty() -> ""
                    isRoleInOptions -> profile.targetRole
                    else -> "Other"
                }
                val customRole = if (!isRoleInOptions && profile.targetRole.isNotEmpty()) profile.targetRole else ""

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        fullName = profile.fullName,
                        email = profile.email,
                        bio = profile.bio,
                        phone = profile.phone,
                        linkedinUrl = profile.linkedinUrl,
                        githubUrl = profile.githubUrl,
                        portfolioUrl = profile.portfolioUrl,
                        skillsText = profile.skills.joinToString(", "),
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

    fun onBioChanged(bio: String) {
        _uiState.update { it.copy(bio = bio) }
    }

    fun onPhoneChanged(phone: String) {
        _uiState.update { it.copy(phone = phone) }
    }

    fun onLinkedinUrlChanged(linkedinUrl: String) {
        _uiState.update { it.copy(linkedinUrl = linkedinUrl) }
    }

    fun onGithubUrlChanged(githubUrl: String) {
        _uiState.update { it.copy(githubUrl = githubUrl) }
    }

    fun onPortfolioUrlChanged(portfolioUrl: String) {
        _uiState.update { it.copy(portfolioUrl = portfolioUrl) }
    }

    fun onSkillsChanged(skillsText: String) {
        _uiState.update { it.copy(skillsText = skillsText) }
    }

    fun onTargetRoleSelected(targetRole: String) {
        _uiState.update { it.copy(targetRole = targetRole) }
    }

    fun onCustomTargetRoleChanged(customTargetRole: String) {
        _uiState.update { it.copy(customTargetRole = customTargetRole) }
    }

    fun saveProfile(onSuccess: () -> Unit) {
        val currentState = _uiState.value
        if (currentState.isSaving || currentState.isSuccess) return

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
                    bio = currentState.bio.trim(),
                    phone = currentState.phone.trim(),
                    linkedinUrl = currentState.linkedinUrl.trim(),
                    githubUrl = currentState.githubUrl.trim(),
                    portfolioUrl = currentState.portfolioUrl.trim(),
                    skills = currentState.skillsText.split(',').map(String::trim).filter(String::isNotEmpty).distinct(),
                    targetRole = finalTargetRole,
                    resumeFileName = if (original.resumeFileName.isNotEmpty()) {
                        original.resumeFileName
                    } else {
                        "${currentState.fullName.trim().replace(" ", "_")}_Resume.pdf"
                    }
                )

                updateProfileUseCase(updatedProfile)
                _uiState.update { it.copy(isSaving = false, isSuccess = true) }
                delay(800)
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
