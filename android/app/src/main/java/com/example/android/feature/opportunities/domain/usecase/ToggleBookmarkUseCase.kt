package com.example.android.feature.opportunities.domain.usecase

import com.example.android.feature.opportunities.domain.repository.OpportunitiesRepository
import javax.inject.Inject

class ToggleBookmarkUseCase @Inject constructor(
    private val repository: OpportunitiesRepository
) {
    suspend operator fun invoke(opportunityId: String) {
        repository.toggleBookmark(opportunityId)
    }
}
