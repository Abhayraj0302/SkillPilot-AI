package com.example.android.feature.portfolio.data.repository

import com.example.android.feature.portfolio.data.remote.PortfolioApi
import com.example.android.feature.portfolio.domain.model.Project
import com.example.android.feature.portfolio.domain.repository.PortfolioRepository
import javax.inject.Inject

class PortfolioRepositoryImpl @Inject constructor(
    private val api: PortfolioApi
) : PortfolioRepository {
    override suspend fun getPortfolio(): List<Project> = emptyList()
    override suspend fun addProject(project: Project) {}
}
