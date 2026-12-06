package com.example.android.feature.skills.presentation.skills

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SkillsViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(SkillsUiState())
    val uiState: StateFlow<SkillsUiState> = _uiState.asStateFlow()

    fun showAddSkillBottomSheet() {
        _uiState.update { it.copy(isAddSkillBottomSheetVisible = true) }
    }

    fun hideAddSkillBottomSheet() {
        _uiState.update { it.copy(isAddSkillBottomSheetVisible = false) }
    }
}
