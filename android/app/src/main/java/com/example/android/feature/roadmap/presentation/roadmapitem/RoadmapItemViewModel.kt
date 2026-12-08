package com.example.android.feature.roadmap.presentation.roadmapitem

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class RoadmapItemViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val itemId: String = savedStateHandle["itemId"] ?: ""
    private val _uiState = MutableStateFlow(RoadmapItemUiState())
    val uiState: StateFlow<RoadmapItemUiState> = _uiState.asStateFlow()
}
