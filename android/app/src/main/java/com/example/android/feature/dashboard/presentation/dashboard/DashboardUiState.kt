package com.example.android.feature.dashboard.presentation.dashboard

import androidx.compose.runtime.Immutable

@Immutable
data class SkillGapItem(
    val name: String,
    val status: String,
    val isAssessed: Boolean = false
)

@Immutable
data class DashboardUiState(
    val greetingPrefix: String = "Welcome back",
    val userName: String = "Student",
    val userDetails: String = "2nd year",
    val readinessScore: Int = 62,
    val gapCount: Int = 3,
    val targetRole: String = "ML Engineer",
    val bannerText: String = "Build proof,\nnot just potential.",
    val topGaps: List<SkillGapItem> = listOf(
        SkillGapItem("SQL", "Self-reported", isAssessed = false),
        SkillGapItem("Statistics", "Assessed", isAssessed = true),
        SkillGapItem("MLOps", "Self-reported", isAssessed = false)
    ),
    val nextStepTitle: String = "Next: Build with pandas",
    val nextStepSubtitle: String = "Week 2 • 3 hours",
    val recommendedOpportunityRole: String = "ML Intern",
    val recommendedOpportunityCompany: String = "NovaTech • Pune",
    val recommendedOpportunityMatch: Int = 78,
    val isLoading: Boolean = true,
    val isProfileLoaded: Boolean = false,
    val errorMessage: String? = null
)
