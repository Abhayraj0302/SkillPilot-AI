package com.example.android.feature.skillgap.domain.model

data class SkillGap(
    val targetRole: String = "ML Engineer",
    val matchedCount: Int = 2,
    val partialCount: Int = 1,
    val missingCount: Int = 2,
    val items: List<GapItem> = emptyList()
)
