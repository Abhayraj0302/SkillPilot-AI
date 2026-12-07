package com.example.android.feature.skillgap.domain.usecase

import com.example.android.feature.skillgap.domain.model.SkillGap
import com.example.android.feature.skillgap.domain.repository.SkillGapRepository
import javax.inject.Inject

class RunGapAnalysisUseCase @Inject constructor(
    private val repository: SkillGapRepository
) {
    suspend operator fun invoke(): SkillGap = repository.runGapAnalysis()
}
