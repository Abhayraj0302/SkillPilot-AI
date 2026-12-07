package com.example.android.feature.careergoal.presentation.careergoal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.feature.careergoal.domain.usecase.GetCareerGoalsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CareerGoalViewModel @Inject constructor(
    private val getCareerGoalsUseCase: GetCareerGoalsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CareerGoalUiState())
    val uiState: StateFlow<CareerGoalUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(isLoading = true, errorMessage = null)
            }
            try {
                val roles = getCareerGoalsUseCase.getAvailableRoles()
                val defaultJd = getCareerGoalsUseCase.getDefaultJobDescription()
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        availableRoles = roles,
                        selectedRole = roles.firstOrNull() ?: "",
                        jobDescriptionText = defaultJd
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = "Failed to load target data: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun selectTab(tab: TargetTab) {
        _uiState.update { currentState ->
            currentState.copy(selectedTab = tab)
        }
    }

    fun selectRole(role: String) {
        _uiState.update { currentState ->
            currentState.copy(selectedRole = role)
        }
    }

    fun updateJobDescription(text: String) {
        _uiState.update { currentState ->
            currentState.copy(jobDescriptionText = text)
        }
    }
}
