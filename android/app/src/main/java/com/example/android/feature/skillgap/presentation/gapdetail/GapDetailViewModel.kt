package com.example.android.feature.skillgap.presentation.gapdetail

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class GapDetailViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(GapDetailUiState())
    val uiState: StateFlow<GapDetailUiState> = _uiState.asStateFlow()
}
