package com.example.android.feature.profile.presentation.editprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.feature.profile.domain.model.CacheFreshness
import com.example.android.feature.profile.domain.model.ProfilePatch
import com.example.android.feature.profile.domain.model.ProfileSyncStatus
import com.example.android.feature.profile.domain.model.SkillMutation
import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.domain.repository.ProfileSaveResult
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
    private var hasEditedInputs = false
    private var refreshInProgress = false

    init {
        observeProfile()
        loadProfile()
    }

    private fun observeProfile() {
        viewModelScope.launch {
            getProfileUseCase.observeProfileSnapshot().collect { snapshot ->
                if (snapshot == null) {
                    if (_uiState.value.originalProfile != null) {
                        hasEditedInputs = false
                        refreshInProgress = false
                        _uiState.value = EditProfileUiState()
                    }
                    return@collect
                }
                if (!hasEditedInputs || _uiState.value.originalProfile == null) {
                    applyProfile(snapshot.profile)
                }
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        isStale = snapshot.freshness == CacheFreshness.STALE,
                        isPendingSync = snapshot.syncStatus == ProfileSyncStatus.PENDING,
                        isSyncFailed = snapshot.syncStatus == ProfileSyncStatus.FAILED,
                        refreshErrorMessage = null
                    )
                }
                if (snapshot.freshness == CacheFreshness.STALE) refreshProfile()
            }
        }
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
                if (!hasEditedInputs) applyProfile(profile)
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

    private fun applyProfile(profile: StudentProfile) {
        val isRoleInOptions = profile.targetRole in _uiState.value.roleOptions
        val selectedTargetRole = when {
            profile.targetRole.isEmpty() -> ""
            isRoleInOptions -> profile.targetRole
            else -> "Other"
        }
        val customRole = if (!isRoleInOptions && profile.targetRole.isNotEmpty()) profile.targetRole else ""

        var countryCode = "+1"
        var digits = profile.phone
        val trimmedPhone = profile.phone.trim()
        if (trimmedPhone.startsWith("+")) {
            val parts = trimmedPhone.split(" ", limit = 2)
            if (parts.size == 2) {
                countryCode = parts[0]
                digits = parts[1]
            } else if (parts.size == 1) {
                val matchingCountry = PredefinedCountries.firstOrNull { trimmedPhone.startsWith(it.dialCode) }
                if (matchingCountry != null) {
                    countryCode = matchingCountry.dialCode
                    digits = trimmedPhone.removePrefix(matchingCountry.dialCode).trim()
                }
            }
        }

        hasEditedInputs = false
        _uiState.update { currentState ->
            currentState.copy(
                isLoading = false,
                fullName = profile.fullName,
                email = profile.email,
                bio = profile.bio,
                phoneDigits = digits,
                selectedCountryCode = countryCode,
                linkedinUrl = profile.linkedinUrl,
                githubUrl = profile.githubUrl,
                portfolioUrl = profile.portfolioUrl,
                skillsText = profile.skills.joinToString(", "),
                targetRole = selectedTargetRole,
                customTargetRole = customRole,
                hasChanges = false,
                originalProfile = profile
            )
        }
    }

    private fun refreshProfile() {
        if (refreshInProgress) return
        refreshInProgress = true
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, refreshErrorMessage = null) }
            try {
                getProfileUseCase.refreshProfile(force = true)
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
        refreshProfile()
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

    fun onFullNameChanged(fullName: String) {
        hasEditedInputs = true
        _uiState.update { it.copy(fullName = fullName, hasChanges = true, errorMessage = null) }
    }

    fun onEmailChanged(email: String) {}

    fun onBioChanged(bio: String) {
        hasEditedInputs = true
        _uiState.update { it.copy(bio = bio, hasChanges = true) }
    }

    fun onPhoneDigitsChanged(phoneDigits: String) {
        hasEditedInputs = true
        _uiState.update { it.copy(phoneDigits = phoneDigits, hasChanges = true) }
    }

    fun onCountryCodeSelected(countryCode: String) {
        hasEditedInputs = true
        _uiState.update { it.copy(selectedCountryCode = countryCode, hasChanges = true) }
    }

    fun onLinkedinUrlChanged(linkedinUrl: String) {
        hasEditedInputs = true
        _uiState.update { it.copy(linkedinUrl = linkedinUrl, hasChanges = true) }
    }

    fun onGithubUrlChanged(githubUrl: String) {
        hasEditedInputs = true
        _uiState.update { it.copy(githubUrl = githubUrl, hasChanges = true) }
    }

    fun onPortfolioUrlChanged(portfolioUrl: String) {
        hasEditedInputs = true
        _uiState.update { it.copy(portfolioUrl = portfolioUrl, hasChanges = true) }
    }

    fun onSkillsChanged(skillsText: String) {
        hasEditedInputs = true
        _uiState.update { it.copy(skillsText = skillsText, hasChanges = true) }
    }

    fun onTargetRoleSelected(targetRole: String) {
        hasEditedInputs = true
        _uiState.update { it.copy(targetRole = targetRole, hasChanges = true) }
    }

    fun onCustomTargetRoleChanged(customTargetRole: String) {
        hasEditedInputs = true
        _uiState.update { it.copy(customTargetRole = customTargetRole, hasChanges = true) }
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

                val original = currentState.originalProfile
                    ?: throw IllegalStateException("Profile is unavailable for editing")
                val fullName = currentState.fullName.trim()
                val bio = currentState.bio.trim()
                val phone = if (currentState.phoneDigits.isBlank()) "" else "${currentState.selectedCountryCode} ${currentState.phoneDigits.trim()}"
                val linkedinUrl = currentState.linkedinUrl.trim()
                val githubUrl = currentState.githubUrl.trim()
                val portfolioUrl = currentState.portfolioUrl.trim()
                val skills = currentState.skillsText.split(',').map(String::trim).filter(String::isNotEmpty).distinct()
                val fields = buildMap {
                    if (fullName != original.fullName) put("fullName", fullName)
                    if (bio != original.bio) put("bio", bio)
                    if (phone != original.phone) put("phone", phone)
                    if (linkedinUrl != original.linkedinUrl) put("linkedinUrl", linkedinUrl)
                    if (githubUrl != original.githubUrl) put("githubUrl", githubUrl)
                    if (portfolioUrl != original.portfolioUrl) put("portfolioUrl", portfolioUrl)
                    if (finalTargetRole != original.targetRole) put("targetRole", finalTargetRole)
                }
                val originalSkills = original.skills.toSet()
                val updatedSkills = skills.toSet()
                val skillChanges = buildMap {
                    (updatedSkills - originalSkills).forEach { put(it, SkillMutation.ADD) }
                    (originalSkills - updatedSkills).forEach { put(it, SkillMutation.REMOVE) }
                }
                val result = updateProfileUseCase(ProfilePatch(fields, skillChanges))
                if (result == ProfileSaveResult.UNCHANGED) {
                    hasEditedInputs = false
                    _uiState.update { it.copy(isSaving = false, isSuccess = false, hasChanges = false) }
                    onSuccess()
                    return@launch
                }
                hasEditedInputs = false
                _uiState.update { it.copy(isSaving = false, isSuccess = false, hasChanges = false) }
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
