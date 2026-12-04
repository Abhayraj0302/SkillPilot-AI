package com.example.android.feature.dashboard.data.repository

import com.example.android.feature.dashboard.data.remote.DashboardApi
import com.example.android.feature.dashboard.domain.model.DashboardSummary
import com.example.android.feature.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

class DashboardRepositoryImpl @Inject constructor(
    private val api: DashboardApi
) : DashboardRepository {
    override suspend fun getDashboardSummary(): DashboardSummary = DashboardSummary()
}
