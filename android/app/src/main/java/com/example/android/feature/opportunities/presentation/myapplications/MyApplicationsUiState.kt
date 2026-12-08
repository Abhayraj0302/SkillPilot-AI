package com.example.android.feature.opportunities.presentation.myapplications

import com.example.android.feature.opportunities.domain.model.Application

data class MyApplicationsUiState(
    val applications: List<Application> = emptyList(),
    val selectedFilter: String = "All",
    val filterOptions: List<String> = listOf("All", "Applied", "Shortlisted", "Interview"),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
