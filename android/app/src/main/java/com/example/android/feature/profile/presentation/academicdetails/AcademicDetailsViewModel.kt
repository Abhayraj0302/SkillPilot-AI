package com.example.android.feature.profile.presentation.academicdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.feature.profile.domain.model.AcademicRecord
import com.example.android.feature.profile.domain.model.CacheFreshness
import com.example.android.feature.profile.domain.model.ProfilePatch
import com.example.android.feature.profile.domain.model.ProfileSnapshot
import com.example.android.feature.profile.domain.model.ProfileSyncStatus
import com.example.android.feature.profile.domain.model.normalizedForComparison
import com.example.android.feature.profile.domain.repository.ProfileSaveResult
import com.example.android.feature.profile.domain.usecase.GetProfileUseCase
import com.example.android.feature.profile.domain.usecase.UpdateAcademicRecordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class AcademicDetailsViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateAcademicRecordUseCase: UpdateAcademicRecordUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AcademicDetailsUiState())
    val uiState: StateFlow<AcademicDetailsUiState> = _uiState.asStateFlow()
    private var originalRecord: AcademicRecord? = null
    private var hasEditedForm = false
    private var hasLoadedProfile = false
    private var refreshStarted = false

    init {
        observeAcademicDetails()
    }

    private fun observeAcademicDetails() {
        viewModelScope.launch {
            getProfileUseCase.observeProfileSnapshot().collect { snapshot ->
                if (snapshot == null) {
                    if (hasLoadedProfile) {
                        hasLoadedProfile = false
                        originalRecord = null
                        hasEditedForm = false
                        refreshStarted = false
                        _uiState.value = AcademicDetailsUiState()
                    } else if (!refreshStarted) {
                        refreshStarted = true
                        refreshProfile(hasCachedData = false)
                    }
                    return@collect
                }

                hasLoadedProfile = true
                val record = snapshot.toAcademicRecord().normalizedForComparison()
                if (!hasEditedForm || originalRecord == null) {
                    originalRecord = record
                    _uiState.update { state ->
                        state.copy(
                            college = record.college,
                            degree = record.degree,
                            branch = record.branch,
                            semester = record.semester,
                            graduationYear = record.graduationYear,
                            hasChanges = false
                        )
                    }
                }
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        hasCachedData = true,
                        isStale = snapshot.freshness == CacheFreshness.STALE,
                        isPendingSync = snapshot.syncStatus == ProfileSyncStatus.PENDING,
                        isSyncFailed = snapshot.syncStatus == ProfileSyncStatus.FAILED,
                        errorMessage = null
                    )
                }

                if (snapshot.freshness == CacheFreshness.STALE && !refreshStarted) {
                    refreshStarted = true
                    refreshProfile(hasCachedData = true)
                }
            }
        }
    }

    fun loadAcademicDetails() {
        refreshStarted = false
        refreshProfile(hasCachedData = _uiState.value.hasCachedData, force = true)
    }

    private fun refreshProfile(hasCachedData: Boolean, force: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isLoading = !hasCachedData,
                    isRefreshing = hasCachedData,
                    refreshErrorMessage = null,
                    errorMessage = if (hasCachedData) state.errorMessage else null
                )
            }
            try {
                getProfileUseCase.refreshProfile(force)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        refreshErrorMessage = if (hasCachedData) {
                            "Could not refresh cached details."
                        } else {
                            null
                        },
                        errorMessage = if (hasCachedData) state.errorMessage else {
                            "Failed to load academic details: ${e.localizedMessage}"
                        }
                    )
                }
            } finally {
                _uiState.update { it.copy(isLoading = false, isRefreshing = false) }
            }
        }
    }

    fun onCollegeSelected(college: String) {
        hasEditedForm = true
        _uiState.update { it.copy(college = college, hasChanges = true) }
    }

    fun onDegreeSelected(degree: String) {
        hasEditedForm = true
        _uiState.update { it.copy(degree = degree, hasChanges = true) }
    }

    fun onBranchSelected(branch: String) {
        hasEditedForm = true
        _uiState.update { it.copy(branch = branch, hasChanges = true) }
    }

    fun onSemesterSelected(semester: String) {
        hasEditedForm = true
        _uiState.update { it.copy(semester = semester, hasChanges = true) }
    }

    fun onGraduationYearSelected(year: String) {
        hasEditedForm = true
        _uiState.update { it.copy(graduationYear = year, hasChanges = true) }
    }

    fun saveAcademicDetails(onSuccess: () -> Unit) {
        val currentState = _uiState.value
        if (currentState.isSaving || currentState.isLoading) return

        val record = AcademicRecord(
            college = currentState.college,
            degree = currentState.degree,
            branch = currentState.branch,
            semester = currentState.semester,
            graduationYear = currentState.graduationYear
        ).normalizedForComparison()
        val original = originalRecord
        if (original == null) {
            _uiState.update { it.copy(errorMessage = "Academic details are not available yet.") }
            return
        }
        if (record == original.normalizedForComparison()) {
            hasEditedForm = false
            _uiState.update { it.copy(hasChanges = false) }
            onSuccess()
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                val fields = buildMap {
                    if (record.college != original.college) put("college", record.college)
                    if (record.degree != original.degree) put("degree", record.degree)
                    if (record.branch != original.branch) put("branch", record.branch)
                    if (record.semester != original.semester) put("yearOfStudy", record.semester)
                    if (record.graduationYear != original.graduationYear) put("graduationYear", record.graduationYear)
                }
                val result = updateAcademicRecordUseCase(ProfilePatch(fields))
                if (result == ProfileSaveResult.UNCHANGED) {
                    hasEditedForm = false
                    _uiState.update { it.copy(isSaving = false, hasChanges = false) }
                    onSuccess()
                    return@launch
                }
                originalRecord = record
                hasEditedForm = false
                _uiState.update { it.copy(isSaving = false, isSuccess = false, hasChanges = false) }
                onSuccess()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { currentState ->
                    currentState.copy(
                        isSaving = false,
                        errorMessage = "Failed to save academic details: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun retryRefresh() {
        refreshStarted = true
        refreshProfile(hasCachedData = _uiState.value.hasCachedData, force = true)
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

    private fun ProfileSnapshot.toAcademicRecord(): AcademicRecord = AcademicRecord(
        college = profile.college,
        degree = profile.degree,
        branch = profile.branch,
        semester = profile.semester,
        graduationYear = profile.graduationYear,
        cgpa = profile.cgpa
    )
}
