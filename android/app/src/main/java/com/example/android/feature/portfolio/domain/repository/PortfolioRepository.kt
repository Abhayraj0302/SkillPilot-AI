package com.example.android.feature.portfolio.domain.repository

import com.example.android.feature.portfolio.domain.model.Project

interface PortfolioRepository {
    suspend fun getPortfolio(): List<Project>
    suspend fun addProject(project: Project)
}
