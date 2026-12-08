package com.example.android.feature.opportunities.domain.usecase

import com.example.android.feature.opportunities.domain.model.Application
import com.example.android.feature.opportunities.domain.repository.OpportunitiesRepository
import javax.inject.Inject

class GetMyApplicationsUseCase @Inject constructor(
    private val repository: OpportunitiesRepository
) {
    suspend operator fun invoke(): List<Application> {
        return repository.getMyApplications()
    }
}
