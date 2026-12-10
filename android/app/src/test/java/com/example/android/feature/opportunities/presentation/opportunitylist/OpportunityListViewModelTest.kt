package com.example.android.feature.opportunities.presentation.opportunitylist

import com.example.android.feature.opportunities.domain.model.Application
import com.example.android.feature.opportunities.domain.model.Opportunity
import com.example.android.feature.opportunities.domain.repository.OpportunitiesRepository
import com.example.android.feature.opportunities.domain.usecase.GetOpportunitiesUseCase
import com.example.android.feature.opportunities.domain.usecase.ToggleBookmarkUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OpportunityListViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    private class FakeOpportunitiesRepository : OpportunitiesRepository {
        val opportunities = listOf(
            Opportunity(
                id = "android",
                title = "Android Engineer",
                company = "Kotlin Labs",
                location = "Remote",
                type = "Full-time",
                matchPercentage = 94,
                skills = listOf("Kotlin", "Compose")
            ),
            Opportunity(
                id = "data",
                title = "Data Intern",
                company = "Numbers Inc",
                location = "Seattle",
                type = "Internship",
                matchPercentage = 82,
                skills = listOf("SQL", "Python")
            )
        )
        var bookmarkToggled = false

        override suspend fun getOpportunities(): List<Opportunity> = opportunities
        override suspend fun getOpportunityDetail(id: String): Opportunity? = opportunities.find { it.id == id }
        override suspend fun apply(opportunityId: String): Application =
            Application(opportunity = opportunities.first { it.id == opportunityId })
        override suspend fun getMyApplications(): List<Application> = emptyList()
        override suspend fun toggleBookmark(opportunityId: String) {
            bookmarkToggled = true
        }
    }

    private lateinit var repository: FakeOpportunitiesRepository
    private lateinit var viewModel: OpportunityListViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeOpportunitiesRepository()
        viewModel = OpportunityListViewModel(
            GetOpportunitiesUseCase(repository),
            ToggleBookmarkUseCase(repository)
        )
        dispatcher.scheduler.runCurrent()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun searchAndFilterChangesUpdateDerivedListInViewModelState() {
        assertEquals(2, viewModel.uiState.value.filteredOpportunities.size)

        viewModel.onSearchQueryChanged("Kotlin")
        assertEquals(listOf("android"), viewModel.uiState.value.filteredOpportunities.map { it.id })

        viewModel.onFilterSelected("High Match")
        assertEquals(listOf("android"), viewModel.uiState.value.filteredOpportunities.map { it.id })

        viewModel.onSearchQueryChanged("no result")
        assertTrue(viewModel.uiState.value.filteredOpportunities.isEmpty())
    }

    @Test
    fun bookmarkStateChangesOnlyAfterRepositorySucceeds() {
        viewModel.toggleBookmark("android")
        dispatcher.scheduler.runCurrent()

        assertTrue(repository.bookmarkToggled)
        assertTrue(viewModel.uiState.value.opportunities.first { it.id == "android" }.isBookmarked)
        assertTrue(viewModel.uiState.value.filteredOpportunities.first { it.id == "android" }.isBookmarked)
    }
}