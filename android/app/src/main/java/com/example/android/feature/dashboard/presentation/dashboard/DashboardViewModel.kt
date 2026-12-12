package com.example.android.feature.dashboard.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.core.datastore.TokenManager
import com.example.android.feature.notifications.domain.usecase.GetNotificationsUseCase
import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.domain.usecase.GetProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val tokenManager: TokenManager,
    private val getNotificationsUseCase: GetNotificationsUseCase? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState.debugSample())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    private var profileLoadJob: Job? = null

    init {
        viewModelScope.launch {
            tokenManager.userFullName
                .filterNotNull()
                .filter { it.isNotBlank() }
                .distinctUntilChanged()
                .collect { storedName ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            userName = extractFirstName(storedName),
                            greetingPrefix = calculateGreetingPrefix()
                        )
                    }
                }
        }
        viewModelScope.launch {
            getProfileUseCase.observeProfile()
                .filterNotNull()
                .distinctUntilChanged()
                .collect(::applyProfile)
        }
        if (getNotificationsUseCase != null) {
            viewModelScope.launch {
                try {
                    val notifications = getNotificationsUseCase()
                    val unreadCount = notifications.count { !it.isRead }
                    _uiState.update { it.copy(unreadNotificationCount = unreadCount) }
                } catch (_: Exception) {
                    // Keep existing fallback state on error
                }
            }
        }
        loadUserProfile()
    }

    fun loadUserProfile() {
        profileLoadJob?.cancel()
        profileLoadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    greetingPrefix = calculateGreetingPrefix(),
                    isLoading = !it.isProfileLoaded,
                    errorMessage = null
                )
            }
            try {
                val profile = getProfileUseCase()
                applyProfile(profile)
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

    private fun applyProfile(profile: StudentProfile) {
        val firstName = if (profile.fullName.isNotBlank()) {
            extractFirstName(profile.fullName)
        } else {
            _uiState.value.userName
        }

        val semesterStr = formatSemester(profile.semester)
        val userDetailsStr = if (semesterStr.isNotBlank()) {
            semesterStr
        } else {
            profile.college.ifBlank { _uiState.value.userDetails }
        }

        _uiState.update { currentState ->
            currentState.copy(
                isLoading = false,
                isProfileLoaded = true,
                errorMessage = null,
                userName = firstName,
                userDetails = userDetailsStr,
                targetRole = profile.targetRole.ifBlank { currentState.targetRole },
                greetingPrefix = calculateGreetingPrefix(),
            )
        }
    }

    private fun extractFirstName(fullName: String): String {
        return fullName.trim().split("\\s+".toRegex()).firstOrNull()?.ifBlank { null } ?: fullName
    }

    private fun formatSemester(yearOrSemester: String): String {
        if (yearOrSemester.contains("Semester", ignoreCase = true)) {
            val match = Regex("Semester\\s*\\d+", RegexOption.IGNORE_CASE).find(yearOrSemester)
            if (match != null) {
                return match.value.replaceFirstChar { it.uppercase() }
            }
        }
        val lower = yearOrSemester.lowercase()
        return when {
            lower.contains("1st") || lower.contains("first") -> "Semester 2"
            lower.contains("2nd") || lower.contains("second") -> "Semester 4"
            lower.contains("3rd") || lower.contains("third") -> "Semester 6"
            lower.contains("4th") || lower.contains("fourth") -> "Semester 8"
            else -> yearOrSemester.ifBlank { "" }
        }
    }

    private fun calculateGreetingPrefix(): String {
        return when (Calendar.getInstance()[Calendar.HOUR_OF_DAY]) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Welcome back"
        }
    }
}
