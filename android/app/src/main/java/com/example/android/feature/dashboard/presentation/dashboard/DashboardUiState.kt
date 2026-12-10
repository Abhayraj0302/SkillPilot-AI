package com.example.android.feature.dashboard.presentation.dashboard

import androidx.compose.runtime.Immutable
import com.example.android.BuildConfig

@Immutable
data class SkillGapItem(
    val name: String,
    val status: String,
    val isAssessed: Boolean = false
)

@Immutable
data class DashboardUiState(
    val greetingPrefix: String = "Welcome back",
    val userName: String = "",
    val userDetails: String = "",
    val readinessScore: Int? = null,
    val gapCount: Int? = null,
    val targetRole: String = "",
    val bannerText: String = "",
    val topGaps: List<SkillGapItem> = emptyList(),
    val nextStepTitle: String = "",
    val nextStepSubtitle: String = "",
    val recommendedOpportunityRole: String = "",
    val recommendedOpportunityCompany: String = "",
    val recommendedOpportunityMatch: Int? = null,
    val isLoading: Boolean = true,
    val isProfileLoaded: Boolean = false,
    val errorMessage: String? = null
) {
    companion object {
        fun debugSample(): DashboardUiState = if (BuildConfig.DEBUG) {
            DashboardUiState(
                userName = "Student",
                userDetails = "2nd year",
                readinessScore = 62,
                gapCount = 3,
                targetRole = "ML Engineer",
                bannerText = "Build proof,\nnot just potential.",
                topGaps = listOf(
                    SkillGapItem("SQL", "Self-reported"),
                    SkillGapItem("Statistics", "Assessed", isAssessed = true),
                    SkillGapItem("MLOps", "Self-reported")
                ),
                nextStepTitle = "Next: Build with pandas",
                nextStepSubtitle = "Week 2 • 3 hours",
                recommendedOpportunityRole = "ML Intern",
                recommendedOpportunityCompany = "NovaTech • Pune",
                recommendedOpportunityMatch = 78
            )
        } else {
            DashboardUiState()
        }
    }
}
