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
                    ).withFilteredOpportunities()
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
        _uiState.update { it.copy(searchQuery = query).withFilteredOpportunities() }
    }

    fun onFilterSelected(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter).withFilteredOpportunities() }
    }

    fun toggleBookmark(opportunityId: String) {
        viewModelScope.launch {
            try {
                toggleBookmarkUseCase(opportunityId)
                _uiState.update { state ->
                    val updatedList = state.opportunities.map { opportunity ->
                        if (opportunity.id == opportunityId) {
                            opportunity.copy(isBookmarked = !opportunity.isBookmarked)
                        } else {
                            opportunity
                        }
                    }
                    state.copy(opportunities = updatedList).withFilteredOpportunities()
                }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                _uiState.update { it.copy(errorMessage = error.message ?: "Failed to update bookmark") }
            }
        }
    }

    private fun OpportunityListUiState.withFilteredOpportunities(): OpportunityListUiState {
        val filtered = opportunities.filter { opportunity ->
            val matchesSearch = searchQuery.isBlank() ||
                opportunity.title.contains(searchQuery, ignoreCase = true) ||
                opportunity.company.contains(searchQuery, ignoreCase = true) ||
                opportunity.skills.any { it.contains(searchQuery, ignoreCase = true) }
            val matchesFilter = when (selectedFilter) {
                "Full-time" -> opportunity.type.contains("Full-time", ignoreCase = true)
                "Internship" -> opportunity.type.contains("Internship", ignoreCase = true)
                "Remote" -> opportunity.location.contains("Remote", ignoreCase = true)
                "High Match" -> opportunity.matchPercentage >= 85
                else -> true
            }
            matchesSearch && matchesFilter
        }
        return copy(filteredOpportunities = filtered)
    }
}
