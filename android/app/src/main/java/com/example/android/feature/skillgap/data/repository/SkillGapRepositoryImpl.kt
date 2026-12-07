package com.example.android.feature.skillgap.data.repository

import com.example.android.core.ui.components.MatchStatus
import com.example.android.feature.skillgap.data.remote.SkillGapApi
import com.example.android.feature.skillgap.domain.model.GapItem
import com.example.android.feature.skillgap.domain.model.SkillGap
import com.example.android.feature.skillgap.domain.repository.SkillGapRepository
import javax.inject.Inject

class SkillGapRepositoryImpl @Inject constructor(
    private val api: SkillGapApi
) : SkillGapRepository {
    override suspend fun runGapAnalysis(): SkillGap = SkillGap(
        targetRole = "ML Engineer",
        matchedCount = 2,
        partialCount = 1,
        missingCount = 2,
        items = listOf(
            GapItem("1", "Python", "Verified", MatchStatus.MATCHED),
            GapItem("2", "Scikit learn", "Verified", MatchStatus.MATCHED),
            GapItem("3", "Statistics", "Assessed", MatchStatus.PARTIAL),
            GapItem("4", "SQL", "Self-reported", MatchStatus.MISSING),
            GapItem("5", "MLOps", "Self-reported", MatchStatus.MISSING)
        )
    )

    override suspend fun getGapDetail(id: String): GapItem = GapItem("1", "Python", "Verified", MatchStatus.MATCHED)
}
