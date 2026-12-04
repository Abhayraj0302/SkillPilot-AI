package com.example.android.feature.roadmap.domain.usecase

import com.example.android.feature.roadmap.domain.repository.RoadmapRepository
import javax.inject.Inject

class UpdateRoadmapItemUseCase @Inject constructor(
    private val repository: RoadmapRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
