package com.example.android.feature.skills.presentation.addskill

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AddSkillViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(AddSkillUiState())
    val uiState: StateFlow<AddSkillUiState> = _uiState.asStateFlow()
}
