package com.example.android.feature.opportunities.presentation.opportunitylist

import androidx.compose.runtime.Immutable
import com.example.android.feature.opportunities.domain.model.Opportunity

@Immutable
data class OpportunityListUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedFilter: String = "All",
    val filterOptions: List<String> = listOf("All", "Full-time", "Internship", "Remote", "High Match"),
    val totalMatchesCount: Int = 0,
    val highMatchCount: Int = 0,
    val opportunities: List<Opportunity> = emptyList(),
    val filteredOpportunities: List<Opportunity> = emptyList()
)
