package com.example.android.feature.portfolio.domain.usecase

import com.example.android.feature.portfolio.domain.repository.PortfolioRepository
import javax.inject.Inject

class AddProjectUseCase @Inject constructor(
    private val repository: PortfolioRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
