package com.example.android.feature.careergoal.presentation.careergoal

enum class TargetTab {
    TARGET_ROLE,
    JOB_DESCRIPTION
}

data class CareerGoalUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedTab: TargetTab = TargetTab.TARGET_ROLE,
    val availableRoles: List<String> = emptyList(),
    val selectedRole: String = "",
    val jobDescriptionText: String = ""
)
