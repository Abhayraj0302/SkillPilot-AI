package com.example.android.feature.opportunities.domain.usecase

import com.example.android.feature.opportunities.domain.model.Application
import com.example.android.feature.opportunities.domain.repository.OpportunitiesRepository
import javax.inject.Inject

class ApplyUseCase @Inject constructor(
    private val repository: OpportunitiesRepository
) {
    suspend operator fun invoke(opportunityId: String): Application {
        return repository.apply(opportunityId)
    }
}
