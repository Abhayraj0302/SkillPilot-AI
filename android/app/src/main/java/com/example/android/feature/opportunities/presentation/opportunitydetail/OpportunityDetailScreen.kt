package com.example.android.feature.opportunities.presentation.opportunitydetail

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import com.example.android.R
import com.example.android.core.base.UiEvent
import com.example.android.core.navigation.Routes
import com.example.android.core.ui.components.DetailHeaderCard
import com.example.android.core.ui.components.EmptyState
import com.example.android.core.ui.components.ErrorView
import com.example.android.core.ui.components.Motion
import com.example.android.core.ui.components.SPButton
import com.example.android.core.ui.components.SPCard
import com.example.android.core.ui.components.SkeletonBlock
import com.example.android.core.ui.components.SkillRequirementsCard
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.Spacing
import com.example.android.feature.opportunities.domain.model.Opportunity

@Composable
fun OpportunityDetailScreen(
    modifier: Modifier = Modifier,
    viewModel: OpportunityDetailViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                else -> {}
            }
        }
    }

    OpportunityDetailScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBackClick = onNavigateBack,
        onBookmarkClick = viewModel::toggleBookmark,
        onApplyClick = {
            viewModel.applyForOpportunity(onSuccess = {
                onNavigateToRoute(Routes.MyApplications.route)
            })
        },
        onMyApplicationsClick = {
            onNavigateToRoute(Routes.MyApplications.route)
        },
        onRetryClick = { viewModel.loadDetail("opp_1") },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpportunityDetailScreenContent(
    uiState: OpportunityDetailUiState,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onBackClick: () -> Unit = {},
    onBookmarkClick: () -> Unit = {},
    onApplyClick: () -> Unit = {},
    onMyApplicationsClick: () -> Unit = {},
    onRetryClick: () -> Unit = {}
) {
    val opportunity = uiState.opportunity

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                        text = stringResource(R.string.opportunity_detail_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )

                    IconButton(
                        onClick = onBookmarkClick,
                        modifier = Modifier
                            .size(42.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        val isBookmarked = opportunity?.isBookmarked ?: false
                        Icon(
                            imageVector = if (isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp)
                        )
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
                .padding(horizontal = Spacing.xl, vertical = Spacing.md)
        ) {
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
                        state.opportunity == null -> 2
                        else -> 3
                    }
                },
                label = "OpportunityDetailContentTransition"
            ) { currentState ->
                when {
                    currentState.isLoading -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SkeletonBlock(
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        )
                        SkeletonBlock(
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        )
                        SkeletonBlock(
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        )
                    }
                }

                uiState.errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorView(
                            message = uiState.errorMessage,
                            onRetry = onRetryClick
                        )
                    }
                }

                opportunity == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyState(
                            message = stringResource(R.string.opportunity_not_found)
                        )
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // 1. Header Role Card
                        DetailHeaderCard(opportunity = opportunity)

                        Spacer(modifier = Modifier.height(20.dp))

                        // 2. Required Skills & Proof Card
                        SkillRequirementsCard(skills = opportunity.skills)

                        Spacer(modifier = Modifier.height(20.dp))

                        // 3. Job Description Card
                        SPCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = stringResource(R.string.job_description_header),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = opportunity.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // 4. Role Overview Card
                        SPCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = stringResource(R.string.role_overview_header),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                MetadataRow(
                                    label = stringResource(R.string.experience_level_label),
                                    value = opportunity.experienceLevel
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                MetadataRow(
                                    label = stringResource(R.string.department_label),
                                    value = opportunity.department
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                MetadataRow(
                                    label = stringResource(R.string.work_mode_label),
                                    value = opportunity.location
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        // Primary Apply Button
                        val isApplied = uiState.isApplied || opportunity.isApplied
                        SPButton(
                            text = if (isApplied) stringResource(R.string.applied_button) else stringResource(R.string.apply_now),
                            onClick = onApplyClick,
                            enabled = !isApplied,
                            isLoading = uiState.isApplying,
                            icon = {
                                Icon(
                                    imageVector = if (isApplied) Icons.Outlined.Check else Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isApplied) {
                            SPButton(
                                text = stringResource(R.string.my_applications_button),
                                onClick = onMyApplicationsClick,
                                isOutlined = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Secondary Save for later Button
                        SPButton(
                            text = stringResource(R.string.save_for_later),
                            onClick = onBookmarkClick,
                            isOutlined = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun MetadataRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Preview(name = "OpportunityDetail Content Success", showBackground = true, showSystemUi = true)
@Composable
fun OpportunityDetailScreenSuccessPreview() {
    SkillPilotTheme {
        OpportunityDetailScreenContent(
            uiState = OpportunityDetailUiState(
                opportunity = Opportunity(
                    id = "opp_1",
                    title = "Junior Android Developer",
                    company = "TechPulse Labs",
                    location = "San Francisco, CA • Remote",
                    type = "Full-time",
                    matchPercentage = 94,
                    skills = listOf("Kotlin", "Jetpack Compose", "Coroutines", "Hilt"),
                    postedDate = "2 days ago",
                    salaryRange = "$85,000 - $110,000/yr",
                    description = "TechPulse Labs is seeking a passionate Junior Android Developer to build modern, responsive Android applications using Jetpack Compose and Kotlin.",
                    experienceLevel = "Entry Level (0-2 yrs)",
                    department = "Mobile Engineering"
                )
            )
        )
    }
}

@Preview(name = "OpportunityDetail Content Loading", showBackground = true, showSystemUi = true)
@Composable
fun OpportunityDetailScreenLoadingPreview() {
    SkillPilotTheme {
        OpportunityDetailScreenContent(
            uiState = OpportunityDetailUiState(isLoading = true)
        )
    }
}

@Preview(name = "OpportunityDetail Content Error", showBackground = true, showSystemUi = true)
@Composable
fun OpportunityDetailScreenErrorPreview() {
    SkillPilotTheme {
        OpportunityDetailScreenContent(
            uiState = OpportunityDetailUiState(errorMessage = "Failed to load opportunity detail")
        )
    }
}

@Preview(name = "OpportunityDetail Content Empty", showBackground = true, showSystemUi = true)
@Composable
fun OpportunityDetailScreenEmptyPreview() {
    SkillPilotTheme {
        OpportunityDetailScreenContent(
            uiState = OpportunityDetailUiState(opportunity = null)
        )
    }
}
