package com.example.android.feature.skillgap.presentation.skillgap

import com.example.android.feature.skillgap.domain.model.GapItem

data class SkillGapUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val targetRole: String = "ML Engineer",
    val matchedCount: Int = 2,
    val partialCount: Int = 1,
    val missingCount: Int = 2,
    val items: List<GapItem> = emptyList()
)
