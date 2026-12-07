package com.example.android.feature.roadmap.domain.usecase

import com.example.android.feature.roadmap.domain.repository.RoadmapRepository
import javax.inject.Inject

class GetSuggestedTargetsUseCase @Inject constructor(
    private val repository: RoadmapRepository
) {
    suspend operator fun invoke(): List<String> = repository.getSuggestedTargets()
}
