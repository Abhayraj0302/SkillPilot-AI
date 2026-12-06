package com.example.android.feature.skills.presentation.skills

import androidx.compose.runtime.Immutable

@Immutable
data class SkillDisplayModel(
    val name: String,
    val subtitle: String,
    val badgeStatus: String,
    val progress: Float? = null
)

@Immutable
data class SkillCategoryGroup(
    val categoryName: String,
    val skills: List<SkillDisplayModel>
)

@Immutable
data class SkillsUiState(
    val totalSkillsCount: Int = 8,
    val verifiedCount: Int = 3,
    val categories: List<SkillCategoryGroup> = listOf(
        SkillCategoryGroup(
            categoryName = "Programming & data",
            skills = listOf(
                SkillDisplayModel("Python", "Intermediate • 78 / 100", "Verified", 0.78f),
                SkillDisplayModel("SQL", "Beginner • self declared", "Self-reported", null)
            )
        ),
        SkillCategoryGroup(
            categoryName = "Machine learning",
            skills = listOf(
                SkillDisplayModel("Statistics", "Foundational • 58 / 100", "Assessed", 0.58f),
                SkillDisplayModel("Scikit learn", "Intermediate • project evidence", "Verified", 0.70f)
            )
        )
    ),
    val isLoading: Boolean = false,
    val isAddSkillBottomSheetVisible: Boolean = false
)
