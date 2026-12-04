package com.example.android.feature.skillgap.data.repository

import com.example.android.feature.skillgap.data.remote.SkillGapApi
import com.example.android.feature.skillgap.domain.model.GapItem
import com.example.android.feature.skillgap.domain.model.SkillGap
import com.example.android.feature.skillgap.domain.repository.SkillGapRepository
import javax.inject.Inject

class SkillGapRepositoryImpl @Inject constructor(
    private val api: SkillGapApi
) : SkillGapRepository {
    override suspend fun runGapAnalysis(): SkillGap = SkillGap()
    override suspend fun getGapDetail(id: String): GapItem = GapItem()
}
