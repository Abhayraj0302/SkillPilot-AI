package com.example.android.feature.dashboard.domain.repository

import com.example.android.feature.dashboard.domain.model.DashboardSummary

interface DashboardRepository {
    suspend fun getDashboardSummary(): DashboardSummary
}
