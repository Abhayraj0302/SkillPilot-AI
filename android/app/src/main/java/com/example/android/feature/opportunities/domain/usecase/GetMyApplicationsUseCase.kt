package com.example.android.feature.opportunities.domain.usecase

import com.example.android.feature.opportunities.domain.repository.OpportunitiesRepository
import javax.inject.Inject

class GetMyApplicationsUseCase @Inject constructor(
    private val repository: OpportunitiesRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
