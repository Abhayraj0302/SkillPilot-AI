package com.example.android.feature.profile.presentation.academicdetails

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AcademicDetailsViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(AcademicDetailsUiState())
    val uiState: StateFlow<AcademicDetailsUiState> = _uiState.asStateFlow()
}
