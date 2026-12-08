package com.example.android.feature.opportunities.domain.repository

import com.example.android.feature.opportunities.domain.model.Application
import com.example.android.feature.opportunities.domain.model.Opportunity

interface OpportunitiesRepository {
    suspend fun getOpportunities(): List<Opportunity>
    suspend fun getOpportunityDetail(id: String): Opportunity?
    suspend fun apply(opportunityId: String): Application
    suspend fun getMyApplications(): List<Application>
    suspend fun toggleBookmark(opportunityId: String)
}
