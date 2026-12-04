package com.example.android.feature.skillgap.domain.repository

import com.example.android.feature.skillgap.domain.model.GapItem
import com.example.android.feature.skillgap.domain.model.SkillGap

interface SkillGapRepository {
    suspend fun runGapAnalysis(): SkillGap
    suspend fun getGapDetail(id: String): GapItem
}
