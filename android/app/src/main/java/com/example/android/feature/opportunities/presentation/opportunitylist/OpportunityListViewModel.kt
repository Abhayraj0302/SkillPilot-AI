package com.example.android.feature.opportunities.presentation.opportunitylist

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class OpportunityListViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(OpportunityListUiState())
    val uiState: StateFlow<OpportunityListUiState> = _uiState.asStateFlow()
}
