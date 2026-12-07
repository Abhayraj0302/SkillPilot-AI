package com.example.android.feature.roadmap.presentation.roadmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.feature.roadmap.domain.usecase.GetSuggestedTargetsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoadmapViewModel @Inject constructor(
    private val getSuggestedTargetsUseCase: GetSuggestedTargetsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoadmapUiState())
    val uiState: StateFlow<RoadmapUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(isLoading = true, errorMessage = null)
            }
            try {
                val targets = getSuggestedTargetsUseCase()
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        suggestedTargets = targets,
                        selectedTarget = targets.firstOrNull()
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = "Failed to load suggested targets: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun selectTarget(target: String) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedTarget = if (currentState.selectedTarget == target) null else target
            )
        }
    }

    fun setUploadedFileName(fileName: String) {
        _uiState.update { currentState ->
            currentState.copy(uploadedFileName = fileName)
        }
    }
}
