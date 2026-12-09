package com.example.android.feature.profile.presentation.academicdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.feature.profile.domain.model.AcademicRecord
import com.example.android.feature.profile.domain.usecase.GetProfileUseCase
import com.example.android.feature.profile.domain.usecase.UpdateAcademicRecordUseCase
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
class AcademicDetailsViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateAcademicRecordUseCase: UpdateAcademicRecordUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AcademicDetailsUiState())
    val uiState: StateFlow<AcademicDetailsUiState> = _uiState.asStateFlow()

    init {
        loadAcademicDetails()
    }

    fun loadAcademicDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val profile = getProfileUseCase()
                val semesterOptions = _uiState.value.semesterOptions
                val initialSemester = when {
                    profile.semester in semesterOptions -> profile.semester
                    profile.semester.contains("Semester", ignoreCase = true) -> {
                        val num = Regex("\\d+").find(profile.semester)?.value
                        if (num != null && num.toIntOrNull() in 1..8) "Semester $num" else "Semester 4"
                    }
                    else -> "Semester 4"
                }

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        college = profile.college,
                        branch = profile.branch,
                        semester = initialSemester
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = "Failed to load academic details: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun onCollegeSelected(college: String) {
        _uiState.update { it.copy(college = college) }
    }

    fun onDegreeSelected(degree: String) {
        _uiState.update { it.copy(degree = degree) }
    }

    fun onBranchSelected(branch: String) {
        _uiState.update { it.copy(branch = branch) }
    }

    fun onSemesterSelected(semester: String) {
        _uiState.update { it.copy(semester = semester) }
    }

    fun onGraduationYearSelected(year: String) {
        _uiState.update { it.copy(graduationYear = year) }
    }

    fun saveAcademicDetails(onSuccess: () -> Unit) {
        val currentState = _uiState.value
        if (currentState.isSaving || currentState.isSuccess) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                val record = AcademicRecord(
                    college = currentState.college,
                    degree = currentState.degree,
                    branch = currentState.branch,
                    semester = currentState.semester,
                    graduationYear = currentState.graduationYear
                )
                updateAcademicRecordUseCase(record)
                _uiState.update { it.copy(isSaving = false, isSuccess = true) }
                delay(800)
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
}
