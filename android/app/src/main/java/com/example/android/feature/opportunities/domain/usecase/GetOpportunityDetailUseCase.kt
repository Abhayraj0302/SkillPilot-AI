package com.example.android.feature.opportunities.domain.usecase

import com.example.android.feature.opportunities.domain.model.Opportunity
import com.example.android.feature.opportunities.domain.repository.OpportunitiesRepository
import javax.inject.Inject

class GetOpportunityDetailUseCase @Inject constructor(
    private val repository: OpportunitiesRepository
) {
    suspend operator fun invoke(id: String): Opportunity? {
        return repository.getOpportunityDetail(id)
    }
}
