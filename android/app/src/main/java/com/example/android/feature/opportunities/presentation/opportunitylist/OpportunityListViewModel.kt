package com.example.android.feature.opportunities.presentation.opportunitylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.feature.opportunities.domain.usecase.GetOpportunitiesUseCase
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
class OpportunityListViewModel @Inject constructor(
    private val getOpportunitiesUseCase: GetOpportunitiesUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OpportunityListUiState())
    val uiState: StateFlow<OpportunityListUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(isLoading = true, errorMessage = null)
            }
            try {
                val items = getOpportunitiesUseCase()
                val highMatchCount = items.count { it.matchPercentage >= 85 }
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        totalMatchesCount = items.size,
                        highMatchCount = highMatchCount,
                        opportunities = items
                    )
                }
            } catch (e: Exception) {
                if (e is CancellationException) {
                    throw e
                }
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = "Failed to load opportunities: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onFilterSelected(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun toggleBookmark(opportunityId: String) {
        viewModelScope.launch {
            try {
                toggleBookmarkUseCase(opportunityId)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
        _uiState.update { state ->
            val updatedList = state.opportunities.map { opp ->
                if (opp.id == opportunityId) {
                    opp.copy(isBookmarked = !opp.isBookmarked)
                } else opp
            }
            state.copy(opportunities = updatedList)
        }
    }
}
