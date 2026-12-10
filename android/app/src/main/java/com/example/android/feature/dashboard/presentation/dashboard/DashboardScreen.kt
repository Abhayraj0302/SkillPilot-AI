package com.example.android.feature.dashboard.presentation.dashboard

import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.R
import com.example.android.core.navigation.Routes
import com.example.android.core.ui.components.AnimatedNumberText
import com.example.android.core.ui.components.ErrorView
import com.example.android.core.ui.components.EmptyState
import com.example.android.core.ui.components.InlineErrorNotice
import com.example.android.core.ui.components.SPProgressBar
import com.example.android.core.ui.components.SkeletonBlock
import com.example.android.core.ui.components.StatusBadge
import com.example.android.core.ui.components.badgeToneFor
import com.example.android.core.ui.theme.RobotoMono
import com.example.android.core.ui.theme.SkillPilotBellBackground
import com.example.android.core.ui.theme.SkillPilotBellIconTint
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.Spacing
import com.example.android.core.ui.theme.skillPilotColors
import com.example.android.core.util.FeatureFlags
import com.example.android.feature.auth.presentation.session.SessionViewModel

@Immutable
data class DashboardGapInfo(
    val name: String,
    val status:String,
    val isAssessed: Boolean
)

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
    sessionViewModel: SessionViewModel = hiltViewModel(),
    onNavigateToRoute: (String) -> Unit = {},
    onLoggedOut: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val topGaps = remember(uiState.topGaps) {
        uiState.topGaps.map { DashboardGapInfo(it.name, it.status, it.isAssessed) }
    }

    DashboardScreenContent(
        modifier = modifier,
        greetingPrefix = uiState.greetingPrefix,
        userName = uiState.userName,
        userDetails = uiState.userDetails,
        readinessScore = uiState.readinessScore,
        gapCount = uiState.gapCount,
        targetRole = uiState.targetRole,
        bannerText = uiState.bannerText,
        topGaps = topGaps,
        nextStepTitle = uiState.nextStepTitle,
        nextStepSubtitle = uiState.nextStepSubtitle,
        recommendedOpportunityRole = uiState.recommendedOpportunityRole,
        recommendedOpportunityCompany = uiState.recommendedOpportunityCompany,
        recommendedOpportunityMatch = uiState.recommendedOpportunityMatch,
        isLoading = uiState.isLoading && !uiState.isProfileLoaded,
        isProfileLoaded = uiState.isProfileLoaded,
        errorMessage = uiState.errorMessage,
        onRetry = viewModel::loadUserProfile,
        onNavigateToRoute = onNavigateToRoute,
        onLogoutClick = {
            sessionViewModel.logout(onSuccess = onLoggedOut)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreenContent(
    modifier: Modifier = Modifier,
    greetingPrefix: String = "Welcome back",
    userName: String = "Student",
    userDetails: String = "2nd year",
    readinessScore: Int? = null,
    gapCount: Int? = null,
    targetRole: String = "",
    bannerText: String = "",
    topGaps: List<DashboardGapInfo> = emptyList(),
    nextStepTitle: String = "",
    nextStepSubtitle: String = "",
    recommendedOpportunityRole: String = "",
    recommendedOpportunityCompany: String = "",
    recommendedOpportunityMatch: Int? = null,
    isLoading: Boolean = false,
    isProfileLoaded: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        if (errorMessage != null && !isProfileLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                ErrorView(
                    message = errorMessage,
                    onRetry = onRetry
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(horizontal = Spacing.xl, vertical = Spacing.lg)
            ) {
                // Header Row (Avatar, Name, Bell)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SkeletonBlock(shape = CircleShape, modifier = Modifier.size(44.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SkeletonBlock(modifier = Modifier.width(152.dp).height(18.dp))
                                SkeletonBlock(modifier = Modifier.width(104.dp).height(14.dp))
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(
                                    role = Role.Button,
                                    onClickLabel = stringResource(R.string.profile)
                                ) { onNavigateToRoute(Routes.Profile.route) }
                        ) {
                            // Avatar Circle navigating to Profile
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.skillPilotColors.avatar,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = stringResource(R.string.profile),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = stringResource(R.string.greeting_format, greetingPrefix, userName),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (userDetails.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = userDetails,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Bell Icon Button with Minimum Interactive Touch Target & Ripple Clipping
                    Surface(
                        onClick = { onNavigateToRoute(Routes.Notifications.route) },
                        shape = CircleShape,
                        color = SkillPilotBellBackground,
                        modifier = Modifier
                            .size(42.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = stringResource(R.string.notifications),
                                tint = SkillPilotBellIconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                if (errorMessage != null && isProfileLoaded) {
                    Spacer(modifier = Modifier.height(16.dp))
                    InlineErrorNotice(
                        message = errorMessage,
                        onRetry = onRetry
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Dashboard Title
                Text(
                    text = stringResource(R.string.dashboard_title),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Readiness & Gaps Metric Pills Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Readiness Pill (Lime Yellow)
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (readinessScore == null) {
                                Text(
                                    text = "—",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            } else {
                                AnimatedNumberText(
                                    target = readinessScore,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontFamily = RobotoMono
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.readiness_metric),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // Gaps Pill (White/Dark Surface)
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (gapCount == null) {
                                Text(
                                    text = "—",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            } else {
                                AnimatedNumberText(
                                    target = gapCount,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontFamily = RobotoMono,
                                    format = { String.format(Locale.ROOT, "%02d", it) }
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.gaps_metric),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Banner Card ("Build proof, not just potential.")
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = targetRole.ifBlank { stringResource(R.string.dashboard_target_role_unavailable) },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = bannerText.ifBlank { stringResource(R.string.dashboard_readiness_unavailable) },
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Animated Progress Bar Component
                        if (readinessScore == null) {
                            Text(
                                text = stringResource(R.string.dashboard_score_after_assessment),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            SPProgressBar(progress = readinessScore / 100f)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // AI Generated Badge Row
                        if (readinessScore != null) Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.skillPilotColors.chipNeutral
                            ) {
                                Text(
                                    text = stringResource(R.string.ai_generated),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Text(
                                text = "•",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = stringResource(R.string.medium_confidence),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = stringResource(R.string.why_this),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                textDecoration = TextDecoration.Underline,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(
                                        role = Role.Button,
                                        onClickLabel = stringResource(R.string.why_this_click_label)
                                    ) { /* Handle Why this click */ }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Your top 3 gaps Header
                Text(
                    text = stringResource(R.string.top_gaps_header),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Top Gaps Row with Ripple Clipping
                if (topGaps.isEmpty()) {
                    EmptyState(message = stringResource(R.string.dashboard_no_skill_gaps))
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        topGaps.forEach { gap ->
                            Surface(
                                onClick = {
                                    if (FeatureFlags.ENABLE_STUB_SCREENS) {
                                        onNavigateToRoute(Routes.GapDetail.createRoute(gap.name))
                                    }
                                },
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        text = gap.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    StatusBadge(
                                        text = gap.status,
                                        tone = badgeToneFor(gap.status)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Next Step Banner (Lime Yellow Card with Ripple Clipping)
                if (nextStepTitle.isBlank()) {
                    EmptyState(message = stringResource(R.string.dashboard_no_next_step))
                } else {
                    Surface(
                        onClick = { onNavigateToRoute(Routes.Roadmap.route) },
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = nextStepTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = nextStepSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Recommended for you Header
                Text(
                    text = stringResource(R.string.recommended_header),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Opportunity Card with Ripple Clipping
                if (recommendedOpportunityRole.isBlank() || recommendedOpportunityMatch == null) {
                    EmptyState(message = stringResource(R.string.dashboard_no_recommendations))
                } else {
                    Surface(
                        onClick = { onNavigateToRoute(Routes.OpportunityDetail.route) },
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = recommendedOpportunityRole,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = recommendedOpportunityCompany,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            AnimatedNumberText(
                                target = recommendedOpportunityMatch,
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontFamily = RobotoMono,
                                format = { "$it%" }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardScreenPreview() {
    SkillPilotTheme {
        val sample = DashboardUiState.debugSample()
        DashboardScreenContent(
            userName = sample.userName,
            userDetails = sample.userDetails,
            readinessScore = sample.readinessScore,
            gapCount = sample.gapCount,
            targetRole = sample.targetRole,
            bannerText = sample.bannerText,
            topGaps = sample.topGaps.map { DashboardGapInfo(it.name, it.status, it.isAssessed) },
            nextStepTitle = sample.nextStepTitle,
            nextStepSubtitle = sample.nextStepSubtitle,
            recommendedOpportunityRole = sample.recommendedOpportunityRole,
            recommendedOpportunityCompany = sample.recommendedOpportunityCompany,
            recommendedOpportunityMatch = sample.recommendedOpportunityMatch
        )
    }
}
