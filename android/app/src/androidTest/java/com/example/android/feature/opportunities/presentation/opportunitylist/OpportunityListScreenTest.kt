package com.example.android.feature.opportunities.presentation.opportunitylist

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.android.core.navigation.Routes
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.feature.opportunities.domain.model.Application
import com.example.android.feature.opportunities.domain.model.Opportunity
import com.example.android.feature.opportunities.domain.repository.OpportunitiesRepository
import com.example.android.feature.opportunities.domain.usecase.GetOpportunitiesUseCase
import com.example.android.feature.opportunities.domain.usecase.ToggleBookmarkUseCase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.atomic.AtomicReference

class OpportunityListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun clickingOpportunityNavigatesToItsOwnDetailRoute() {
        val opportunities = listOf(
            Opportunity(id = "opp_1", title = "Junior Android Developer", company = "TechPulse Labs"),
            Opportunity(id = "opp_2", title = "Mobile Software Engineer", company = "NexGen Solutions")
        )
        val viewModel = OpportunityListViewModel(
            getOpportunitiesUseCase = GetOpportunitiesUseCase(FakeOpportunitiesRepository(opportunities)),
            toggleBookmarkUseCase = ToggleBookmarkUseCase(FakeOpportunitiesRepository(opportunities))
        )
        val navigatedRoute = AtomicReference<String?>()

        composeRule.setContent {
            SkillPilotTheme {
                OpportunityListScreen(
                    viewModel = viewModel,
                    onNavigateToRoute = navigatedRoute::set
                )
            }
        }

        composeRule.onNodeWithText("Mobile Software Engineer")
            .performScrollTo()
            .performClick()

        composeRule.runOnIdle {
            assertEquals(Routes.OpportunityDetail.createRoute("opp_2"), navigatedRoute.get())
        }
    }

    private class FakeOpportunitiesRepository(
        private val opportunities: List<Opportunity>
    ) : OpportunitiesRepository {
        override suspend fun getOpportunities(): List<Opportunity> = opportunities

        override suspend fun getOpportunityDetail(id: String): Opportunity? =
            opportunities.firstOrNull { it.id == id }

        override suspend fun apply(opportunityId: String): Application = error("Not used in this test")

        override suspend fun getMyApplications(): List<Application> = emptyList()

        override suspend fun toggleBookmark(opportunityId: String) = Unit
    }
}