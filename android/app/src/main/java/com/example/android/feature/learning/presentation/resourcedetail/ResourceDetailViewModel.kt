package com.example.android.feature.learning.presentation.resourcedetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ResourceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val resourceId: String = savedStateHandle["resourceId"] ?: ""
    private val _uiState = MutableStateFlow(ResourceDetailUiState())
    val uiState: StateFlow<ResourceDetailUiState> = _uiState.asStateFlow()
}
