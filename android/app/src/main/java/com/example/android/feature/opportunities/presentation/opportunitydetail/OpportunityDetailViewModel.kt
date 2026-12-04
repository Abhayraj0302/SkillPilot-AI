package com.example.android.feature.opportunities.presentation.opportunitydetail

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class OpportunityDetailViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(OpportunityDetailUiState())
    val uiState: StateFlow<OpportunityDetailUiState> = _uiState.asStateFlow()
}
