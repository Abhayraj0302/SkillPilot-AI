package com.example.android.feature.roadmap.presentation.roadmap

data class RoadmapUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val suggestedTargets: List<String> = emptyList(),
    val selectedTarget: String? = null,
    val uploadedFileName: String? = null
)
