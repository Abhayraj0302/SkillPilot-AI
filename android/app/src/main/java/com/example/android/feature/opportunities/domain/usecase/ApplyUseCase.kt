package com.example.android.feature.opportunities.domain.usecase

import com.example.android.feature.opportunities.domain.repository.OpportunitiesRepository
import javax.inject.Inject

class ApplyUseCase @Inject constructor(
    private val repository: OpportunitiesRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
