package com.example.android.feature.skillgap.domain.usecase

import com.example.android.feature.skillgap.domain.repository.SkillGapRepository
import javax.inject.Inject

class RunGapAnalysisUseCase @Inject constructor(
    private val repository: SkillGapRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
