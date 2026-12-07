package com.example.android.feature.skillgap.domain.model

import com.example.android.core.ui.components.MatchStatus

data class GapItem(
    val id: String = "",
    val name: String = "",
    val evidenceStatus: String = "Self-reported",
    val matchStatus: MatchStatus = MatchStatus.MISSING
)
