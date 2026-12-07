package com.example.android.feature.skillgap.presentation.skillgap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.feature.skillgap.domain.usecase.RunGapAnalysisUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SkillGapViewModel @Inject constructor(
    private val runGapAnalysisUseCase: RunGapAnalysisUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SkillGapUiState())
    val uiState: StateFlow<SkillGapUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(isLoading = true, errorMessage = null)
            }
            try {
                val gapAnalysis = runGapAnalysisUseCase()
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        targetRole = gapAnalysis.targetRole,
                        matchedCount = gapAnalysis.matchedCount,
                        partialCount = gapAnalysis.partialCount,
                        missingCount = gapAnalysis.missingCount,
                        items = gapAnalysis.items
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = "Failed to run skill gap analysis: ${e.localizedMessage}"
                    )
                }
            }
        }
    }
}
