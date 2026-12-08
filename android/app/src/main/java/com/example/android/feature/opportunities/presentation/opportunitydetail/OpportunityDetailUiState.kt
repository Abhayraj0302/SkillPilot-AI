package com.example.android.feature.opportunities.presentation.opportunitydetail

import androidx.compose.runtime.Immutable
import com.example.android.feature.opportunities.domain.model.Opportunity

@Immutable
data class OpportunityDetailUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val opportunity: Opportunity? = null,
    val isApplying: Boolean = false,
    val isApplied: Boolean = false
)
