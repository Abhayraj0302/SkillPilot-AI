package com.example.android.feature.opportunities.domain.usecase

import com.example.android.feature.opportunities.domain.model.Opportunity
import com.example.android.feature.opportunities.domain.repository.OpportunitiesRepository
import javax.inject.Inject

class GetOpportunitiesUseCase @Inject constructor(
    private val repository: OpportunitiesRepository
) {
    suspend operator fun invoke(): List<Opportunity> {
        return repository.getOpportunities()
    }
}
