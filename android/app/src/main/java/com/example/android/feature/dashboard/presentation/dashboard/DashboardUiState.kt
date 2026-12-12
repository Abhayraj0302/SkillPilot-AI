package com.example.android.feature.dashboard.presentation.dashboard

import androidx.compose.runtime.Immutable
import com.example.android.BuildConfig

enum class QuickActionIcon {
    ASSESSMENT,
    ROADMAP,
    RESUME,
    AI_ASSISTANT,
    JOBS
}

@Immutable
data class QuickActionItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val route: String,
    val iconType: QuickActionIcon
)

@Immutable
data class SkillGapItem(
    val name: String,
    val status: String,
    val isAssessed: Boolean = false
)

@Immutable
data class DailyStreakInfo(
    val streakDays: Int = 5,
    val dailyMinutesSpent: Int = 25,
    val dailyMinutesGoal: Int = 30,
    val activeDays: List<Boolean> = listOf(true, true, true, true, true, false, false)
)

@Immutable
data class AiInsightInfo(
    val title: String = "AI Co-pilot Insight",
    val insightText: String = "Students in ML Engineer tracks who complete SQL & Python assessments see a 35% higher opportunity match rate!",
    val actionLabel: String = "Chat with Co-pilot"
)

@Immutable
data class SkillMilestoneInfo(
    val id: String,
    val name: String,
    val level: String,
    val score: Int,
    val isVerified: Boolean = true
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
    val dailyStreak: DailyStreakInfo = DailyStreakInfo(),
    val aiInsight: AiInsightInfo = AiInsightInfo(),
    val skillMilestones: List<SkillMilestoneInfo> = emptyList(),
    val activeApplicationsCount: Int = 2,
    val unreadNotificationCount: Int = 0,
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
                recommendedOpportunityMatch = 78,
                dailyStreak = DailyStreakInfo(
                    streakDays = 5,
                    dailyMinutesSpent = 25,
                    dailyMinutesGoal = 30,
                    activeDays = listOf(true, true, true, true, true, false, false)
                ),
                aiInsight = AiInsightInfo(
                    title = "AI Co-pilot Insight",
                    insightText = "Students in ML Engineer tracks who complete SQL & Python assessments see a 35% higher opportunity match rate!",
                    actionLabel = "Chat with Co-pilot"
                ),
                skillMilestones = listOf(
                    SkillMilestoneInfo("1", "Python Core", "Intermediate", 88, true),
                    SkillMilestoneInfo("2", "SQL & Databases", "Advanced", 92, true),
                    SkillMilestoneInfo("3", "ML Frameworks", "Beginner", 65, false)
                ),
                activeApplicationsCount = 2,
                unreadNotificationCount = 0
            )
        } else {
            DashboardUiState()
        }
    }
}
