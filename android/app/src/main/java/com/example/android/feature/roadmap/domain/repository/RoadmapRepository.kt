package com.example.android.feature.roadmap.domain.repository

import com.example.android.feature.roadmap.domain.model.Roadmap
import com.example.android.feature.roadmap.domain.model.RoadmapItem

interface RoadmapRepository {
    suspend fun generateRoadmap(): Roadmap
    suspend fun getRoadmap(): Roadmap
    suspend fun updateRoadmapItem(item: RoadmapItem)
    suspend fun getSuggestedTargets(): List<String>
}
