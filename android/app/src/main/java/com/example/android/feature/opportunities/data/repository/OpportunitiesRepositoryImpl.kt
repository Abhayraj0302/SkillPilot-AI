package com.example.android.feature.opportunities.data.repository

import com.example.android.feature.opportunities.data.remote.OpportunitiesApi
import com.example.android.feature.opportunities.domain.model.Application
import com.example.android.feature.opportunities.domain.model.Opportunity
import com.example.android.feature.opportunities.domain.repository.OpportunitiesRepository
import javax.inject.Inject

class OpportunitiesRepositoryImpl @Inject constructor(
    private val api: OpportunitiesApi
) : OpportunitiesRepository {
    override suspend fun getOpportunities(): List<Opportunity> = emptyList()
    override suspend fun apply(opportunityId: String): Application = Application()
    override suspend fun getMyApplications(): List<Application> = emptyList()
}
