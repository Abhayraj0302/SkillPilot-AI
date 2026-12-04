package com.example.android.feature.onboarding.domain.usecase

import com.example.android.feature.onboarding.domain.repository.OnboardingRepository
import javax.inject.Inject

class SaveInterestsUseCase @Inject constructor(
    private val repository: OnboardingRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
