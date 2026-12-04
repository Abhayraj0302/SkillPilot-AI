package com.example.android.feature.skills.domain.usecase

import com.example.android.feature.skills.domain.repository.SkillsRepository
import javax.inject.Inject

class GetSkillEvidenceUseCase @Inject constructor(
    private val repository: SkillsRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
