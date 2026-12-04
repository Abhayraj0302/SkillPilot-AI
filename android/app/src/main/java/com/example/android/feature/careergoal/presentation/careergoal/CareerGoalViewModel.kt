package com.example.android.feature.careergoal.presentation.careergoal

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class CareerGoalViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(CareerGoalUiState())
    val uiState: StateFlow<CareerGoalUiState> = _uiState.asStateFlow()
}
