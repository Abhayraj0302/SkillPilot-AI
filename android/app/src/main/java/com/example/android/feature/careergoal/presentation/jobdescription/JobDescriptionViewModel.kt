package com.example.android.feature.careergoal.presentation.jobdescription

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class JobDescriptionViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(JobDescriptionUiState())
    val uiState: StateFlow<JobDescriptionUiState> = _uiState.asStateFlow()
}
