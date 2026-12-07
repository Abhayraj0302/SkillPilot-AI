package com.example.android.feature.roadmap.data.repository

import com.example.android.feature.roadmap.data.local.RoadmapDao
import com.example.android.feature.roadmap.data.remote.RoadmapApi
import com.example.android.feature.roadmap.domain.model.Roadmap
import com.example.android.feature.roadmap.domain.model.RoadmapItem
import com.example.android.feature.roadmap.domain.repository.RoadmapRepository
import javax.inject.Inject

class RoadmapRepositoryImpl @Inject constructor(
    private val api: RoadmapApi,
    private val dao: RoadmapDao
) : RoadmapRepository {
    override suspend fun generateRoadmap(): Roadmap = Roadmap()
    override suspend fun getRoadmap(): Roadmap = Roadmap()
    override suspend fun updateRoadmapItem(item: RoadmapItem) {}
    override suspend fun getSuggestedTargets(): List<String> = listOf("ML Engineer", "Android Developer", "Data Analyst")
}
