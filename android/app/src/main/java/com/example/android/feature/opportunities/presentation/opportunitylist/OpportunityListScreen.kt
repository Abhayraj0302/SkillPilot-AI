package com.example.android.feature.opportunities.presentation.opportunitylist

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.R
import com.example.android.core.navigation.Routes
import com.example.android.core.ui.components.EmptyState
import com.example.android.core.ui.components.ErrorView
import com.example.android.core.ui.components.Motion
import com.example.android.core.ui.components.OpportunityCard
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SPTextField
import com.example.android.core.ui.components.SkeletonBlock
import com.example.android.core.ui.components.rememberCountUp
import com.example.android.core.ui.theme.RobotoMono
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.Spacing
import com.example.android.feature.opportunities.domain.model.Opportunity

@Composable
fun OpportunityListScreen(
    modifier: Modifier = Modifier,
    viewModel: OpportunityListViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OpportunityListScreenContent(
        uiState = uiState,
        onBackClick = onNavigateBack,
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onFilterSelect = viewModel::onFilterSelected,
        onBookmarkClick = viewModel::toggleBookmark,
        onOpportunityClick = { _ ->
            onNavigateToRoute(Routes.OpportunityDetail.route)
        },
        onMyApplicationsClick = {
            onNavigateToRoute(Routes.MyApplications.route)
        },
        onRetryClick = viewModel::loadData,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpportunityListScreenContent(
    uiState: OpportunityListUiState,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onFilterSelect: (String) -> Unit = {},
    onBookmarkClick: (String) -> Unit = {},
    onOpportunityClick: (Opportunity) -> Unit = {},
    onMyApplicationsClick: () -> Unit = {},
    onRetryClick: () -> Unit = {}
) {
    val animatedMatchesCount by rememberCountUp(target = uiState.totalMatchesCount)
    val animatedHighMatchCount by rememberCountUp(target = uiState.highMatchCount)

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onBackClick,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .size(42.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.opportunities_screen_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )

                    Surface(
                        onClick = onMyApplicationsClick,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .size(42.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.WorkOutline,
                                contentDescription = stringResource(R.string.my_applications_button),
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = Spacing.xl, vertical = Spacing.sm)
        ) {
            // Main Headline
            Text(
                text = stringResource(R.string.opportunities_headline),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = stringResource(R.string.opportunities_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Metric Counters (Matches & High Match)
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Total Matches Pill
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = animatedMatchesCount.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = RobotoMono,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.total_opportunities_label),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // High Match Pill
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = animatedHighMatchCount.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = RobotoMono,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.high_match_count_label),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Search Bar
            SPTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                label = "",
                placeholder = stringResource(R.string.search_opportunities_placeholder),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.filterOptions.forEach { filter ->
                    val isSelected = filter == uiState.selectedFilter
                    FilterChip(
                        selected = isSelected,
                        onClick = { onFilterSelect(filter) },
                        label = { Text(text = filter) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Content States
            AnimatedContent(
                targetState = uiState,
                transitionSpec = {
                    fadeIn(animationSpec = tween(Motion.FADE_DURATION_MS)) togetherWith
                    fadeOut(animationSpec = tween(Motion.FADE_DURATION_MS))
                },
                contentKey = { state ->
                    when {
                        state.isLoading -> 0
                        state.errorMessage != null -> 1
                        state.filteredOpportunities.isEmpty() -> 2
                        else -> 3
                    }
                },
                label = "OpportunityListContentTransition"
            ) { currentState ->
                when {
                    currentState.isLoading -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            repeat(3) {
                                SkeletonBlock(
                                    shape = MaterialTheme.shapes.large,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                )
                            }
                        }
                    }

                    currentState.errorMessage != null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorView(
                                message = currentState.errorMessage,
                                onRetry = onRetryClick
                            )
                        }
                    }

                    currentState.filteredOpportunities.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyState(
                                message = stringResource(R.string.no_opportunities_found)
                            )
                        }
                    }

                    else -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            currentState.filteredOpportunities.forEach { opportunity ->
                                OpportunityCard(
                                    opportunity = opportunity,
                                    onClick = { onOpportunityClick(opportunity) },
                                    onBookmarkClick = { onBookmarkClick(opportunity.id) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // View My Applications CTA Button
            SPButton(
                text = stringResource(R.string.my_applications_button),
                onClick = onMyApplicationsClick,
                isOutlined = true,
                icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(name = "OpportunityList Content Success", showBackground = true, showSystemUi = true)
@Composable
fun OpportunityListScreenSuccessPreview() {
    SkillPilotTheme {
        OpportunityListScreenContent(
            uiState = OpportunityListUiState(
                totalMatchesCount = 4,
                highMatchCount = 2,
                opportunities = listOf(
                    Opportunity(
                        id = "opp_1",
                        title = "Junior Android Developer",
                        company = "TechPulse Labs",
                        location = "San Francisco, CA • Remote",
                        type = "Full-time",
                        matchPercentage = 94,
                        skills = listOf("Kotlin", "Jetpack Compose", "Coroutines"),
                        salaryRange = "$85,000 - $110,000/yr"
                    ),
                    Opportunity(
                        id = "opp_2",
                        title = "Mobile Software Engineer",
                        company = "NexGen Solutions",
                        location = "Austin, TX • Hybrid",
                        type = "Full-time",
                        matchPercentage = 88,
                        skills = listOf("Android SDK", "Kotlin", "Room"),
                        salaryRange = "$90,000 - $115,000/yr"
                    )
                )
            )
        )
    }
}

@Preview(name = "OpportunityList Content Loading", showBackground = true, showSystemUi = true)
@Composable
fun OpportunityListScreenLoadingPreview() {
    SkillPilotTheme {
        OpportunityListScreenContent(
            uiState = OpportunityListUiState(isLoading = true)
        )
    }
}

@Preview(name = "OpportunityList Content Error", showBackground = true, showSystemUi = true)
@Composable
fun OpportunityListScreenErrorPreview() {
    SkillPilotTheme {
        OpportunityListScreenContent(
            uiState = OpportunityListUiState(errorMessage = "Failed to load opportunities from server")
        )
    }
}

@Preview(name = "OpportunityList Content Empty", showBackground = true, showSystemUi = true)
@Composable
fun OpportunityListScreenEmptyPreview() {
    SkillPilotTheme {
        OpportunityListScreenContent(
            uiState = OpportunityListUiState(opportunities = emptyList())
        )
    }
}
