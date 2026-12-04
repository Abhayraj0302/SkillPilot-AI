package com.example.android.feature.onboarding.domain.repository

interface OnboardingRepository {
    suspend fun submitConsent()
    suspend fun getColleges()
    suspend fun saveInterests()
}
