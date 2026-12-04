package com.example.android.feature.onboarding.data.repository

import com.example.android.feature.onboarding.data.remote.OnboardingApi
import com.example.android.feature.onboarding.domain.repository.OnboardingRepository
import javax.inject.Inject

class OnboardingRepositoryImpl @Inject constructor(
    private val api: OnboardingApi
) : OnboardingRepository {
    override suspend fun submitConsent() {}
    override suspend fun getColleges() {}
    override suspend fun saveInterests() {}
}
