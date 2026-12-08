package com.example.android.feature.opportunities.presentation.opportunitydetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.android.core.base.BaseViewModel
import com.example.android.core.base.UiEvent
import com.example.android.feature.opportunities.domain.usecase.ApplyUseCase
import com.example.android.feature.opportunities.domain.usecase.GetOpportunityDetailUseCase
import com.example.android.feature.opportunities.domain.usecase.ToggleBookmarkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OpportunityDetailViewModel @Inject constructor(
    private val getOpportunityDetailUseCase: GetOpportunityDetailUseCase,
    private val applyUseCase: ApplyUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
    savedStateHandle: SavedStateHandle
) : BaseViewModel() {

    private val opportunityId: String = savedStateHandle["opportunityId"] ?: "opp_1"

    private val _uiState = MutableStateFlow(OpportunityDetailUiState())
    val uiState: StateFlow<OpportunityDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail(opportunityId)
    }

    fun loadDetail(id: String = opportunityId) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val detail = getOpportunityDetailUseCase(id)
                if (detail != null) {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            opportunity = detail,
                            isApplied = detail.isApplied
                        )
                    }
                } else {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = "Opportunity not found"
                        )
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) {
                    throw e
                }
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = "Failed to load opportunity details: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun toggleBookmark() {
        val oppId = uiState.value.opportunity?.id ?: return
        viewModelScope.launch {
            try {
                toggleBookmarkUseCase(oppId)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
        _uiState.update { currentState ->
            val currentOpp = currentState.opportunity ?: return@update currentState
            currentState.copy(
                opportunity = currentOpp.copy(isBookmarked = !currentOpp.isBookmarked)
            )
        }
    }

    fun applyForOpportunity(onSuccess: () -> Unit = {}) {
        val oppId = uiState.value.opportunity?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isApplying = true) }
            try {
                applyUseCase(oppId)
                _uiState.update { currentState ->
                    currentState.copy(
                        isApplying = false,
                        isApplied = true,
                        opportunity = currentState.opportunity?.copy(isApplied = true)
                    )
                }
                sendEvent(UiEvent.ShowSnackbar("Application submitted successfully!"))
                onSuccess()
            } catch (e: Exception) {
                if (e is CancellationException) {
                    throw e
                }
                val message = e.localizedMessage ?: "Failed to submit application"
                _uiState.update { it.copy(isApplying = false) }
                sendEvent(UiEvent.ShowSnackbar(message))
            }
        }
    }
}
