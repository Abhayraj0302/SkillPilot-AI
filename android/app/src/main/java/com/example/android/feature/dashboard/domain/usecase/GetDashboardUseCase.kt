package com.example.android.feature.dashboard.domain.usecase

import com.example.android.feature.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

class GetDashboardUseCase @Inject constructor(
    private val repository: DashboardRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
