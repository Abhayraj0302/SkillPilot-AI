package com.example.android.feature.opportunities.data.repository

import com.example.android.BuildConfig
import com.example.android.feature.opportunities.data.remote.OpportunitiesApi
import com.example.android.feature.opportunities.domain.model.Application
import com.example.android.feature.opportunities.domain.model.ApplicationStatus
import com.example.android.feature.opportunities.domain.model.Opportunity
import com.example.android.feature.opportunities.domain.repository.OpportunitiesRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpportunitiesRepositoryImpl @Inject constructor(
    private val api: OpportunitiesApi
) : OpportunitiesRepository {

    private val sampleOpportunities = if (BuildConfig.DEBUG) {
        mutableListOf(
            Opportunity(
                id = "opp_1",
                title = "Junior Android Developer",
                company = "TechPulse Labs",
                location = "San Francisco, CA • Remote",
                type = "Full-time",
                matchPercentage = 94,
                skills = listOf("Kotlin", "Jetpack Compose", "Coroutines", "Hilt"),
                postedDate = "2 days ago",
                salaryRange = "$85,000 - $110,000/yr",
                description = "TechPulse Labs is seeking a passionate Junior Android Developer to build modern, responsive Android applications using Jetpack Compose, Kotlin Coroutines, and clean Architecture patterns. You will collaborate closely with AI engineers and backend teams to deliver high-performance user experiences.",
                experienceLevel = "Entry Level (0-2 yrs)",
                department = "Mobile Engineering"
            ),
            Opportunity(
                id = "opp_2",
                title = "Mobile Software Engineer",
                company = "NexGen Solutions",
                location = "Austin, TX • Hybrid",
                type = "Full-time",
                matchPercentage = 88,
                skills = listOf("Android SDK", "Kotlin", "Room", "REST APIs"),
                postedDate = "3 days ago",
                salaryRange = "$90,000 - $115,000/yr",
                description = "NexGen Solutions is hiring a Mobile Software Engineer to scale our flag-ship enterprise application. Ideal candidates have strong proficiency in modern Android architecture, offline-first data caching with Room, and robust REST network integrations.",
                experienceLevel = "Associate (1-3 yrs)",
                department = "Software Platform"
            ),
            Opportunity(
                id = "opp_3",
                title = "Android Engineer Intern",
                company = "CloudScale Inc.",
                location = "Seattle, WA • Remote",
                type = "Internship",
                matchPercentage = 82,
                skills = listOf("Java", "Kotlin", "Git", "MVVM"),
                postedDate = "1 week ago",
                salaryRange = "$40 - $50/hr",
                description = "Join CloudScale Inc. as an Android Engineering Intern for a 12-week summer program. Work alongside senior mentor engineers to ship production Android features while receiving hands-on career coaching.",
                experienceLevel = "Internship / Student",
                department = "Mobile Apps"
            ),
            Opportunity(
                id = "opp_4",
                title = "AI / Mobile Applications Developer",
                company = "Cognitive AI Studio",
                location = "New York, NY • Remote",
                type = "Full-time",
                matchPercentage = 78,
                skills = listOf("Kotlin", "TensorFlow Lite", "Compose", "Python"),
                postedDate = "4 days ago",
                salaryRange = "$95,000 - $125,000/yr",
                description = "Cognitive AI Studio is pioneering on-device machine learning experiences for mobile. We are looking for an AI/Mobile Applications Developer skilled in Kotlin and TensorFlow Lite integrations.",
                experienceLevel = "Mid-Level (2-4 yrs)",
                department = "AI Experience"
            )
        )
    } else {
        mutableListOf()
    }

    private val applicationsList = mutableListOf<Application>()
    private val bookmarkedIds = mutableSetOf<String>()
    private val appliedIds = mutableSetOf<String>()

    override suspend fun getOpportunities(): List<Opportunity> {
        return sampleOpportunities.map { opp ->
            opp.copy(
                isBookmarked = bookmarkedIds.contains(opp.id) || opp.isBookmarked,
                isApplied = appliedIds.contains(opp.id) || opp.isApplied
            )
        }
    }

    override suspend fun getOpportunityDetail(id: String): Opportunity? {
        val opp = sampleOpportunities.find { it.id == id }
        return opp?.let {
            it.copy(
                isBookmarked = bookmarkedIds.contains(it.id) || it.isBookmarked,
                isApplied = appliedIds.contains(it.id) || it.isApplied
            )
        }
    }

    override suspend fun toggleBookmark(opportunityId: String) {
        val index = sampleOpportunities.indexOfFirst { it.id == opportunityId }
        require(index >= 0) { "Opportunity is unavailable" }
        val current = sampleOpportunities[index]
        val newBookmarkedState = !current.isBookmarked
        sampleOpportunities[index] = current.copy(isBookmarked = newBookmarkedState)
        if (newBookmarkedState) {
            bookmarkedIds.add(opportunityId)
        } else {
            bookmarkedIds.remove(opportunityId)
        }
    }

    override suspend fun apply(opportunityId: String): Application {
        val index = sampleOpportunities.indexOfFirst { it.id == opportunityId }
        require(index >= 0) { "Opportunity is unavailable" }
        appliedIds.add(opportunityId)
        val opportunityToApply = sampleOpportunities[index].copy(isApplied = true)
        sampleOpportunities[index] = opportunityToApply

        val existingApp = applicationsList.find { it.opportunity.id == opportunityId }
        if (existingApp != null) {
            return existingApp
        }

        val newApplication = Application(
            id = "app_$opportunityId",
            opportunity = opportunityToApply,
            appliedDate = "Just now",
            status = ApplicationStatus.Applied,
            statusMessage = "Application submitted. Under initial review."
        )
        applicationsList.add(0, newApplication)
        return newApplication
    }

    override suspend fun getMyApplications(): List<Application> {
        return applicationsList.toList()
    }
}
