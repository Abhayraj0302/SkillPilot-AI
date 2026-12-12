package com.example.android.feature.dashboard.presentation.dashboard

import java.util.Locale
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
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WorkOutline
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.R
import com.example.android.core.navigation.Routes
import com.example.android.core.ui.components.AnimatedNumberText
import com.example.android.core.ui.components.EmptyState
import com.example.android.core.ui.components.ErrorView
import com.example.android.core.ui.components.InlineErrorNotice
import com.example.android.core.ui.components.NotificationBadgeBox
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
    val status: String,
    val isAssessed: Boolean,
)

private data class QuickActionUiModel(
    val titleRes: Int,
    val subtitleRes: Int,
    val route: String,
    val icon: ImageVector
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
        dailyStreak = uiState.dailyStreak,
        aiInsight = uiState.aiInsight,
        skillMilestones = uiState.skillMilestones,
        activeApplicationsCount = uiState.activeApplicationsCount,
        unreadNotificationCount = uiState.unreadNotificationCount,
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
    dailyStreak: DailyStreakInfo = DailyStreakInfo(),
    aiInsight: AiInsightInfo = AiInsightInfo(),
    skillMilestones: List<SkillMilestoneInfo> = emptyList(),
    activeApplicationsCount: Int = 2,
    unreadNotificationCount: Int = 0,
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

                    // Bell Icon Button with Transitions.dev Notification Badge
                    NotificationBadgeBox(
                        visible = unreadNotificationCount > 0
                    ) {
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
                }

                if (errorMessage != null) {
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
                    // Readiness Pill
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

                    // Gaps Pill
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

                Spacer(modifier = Modifier.height(24.dp))

                // SECTION 1: QUICK ACTIONS HUB
                Text(
                    text = stringResource(R.string.quick_actions_header),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() }
                )

                Spacer(modifier = Modifier.height(12.dp))

                val quickActions = remember {
                    listOf(
                        QuickActionUiModel(
                            titleRes = R.string.quick_action_assess_title,
                            subtitleRes = R.string.quick_action_assess_sub,
                            route = Routes.AssessmentList.route,
                            icon = Icons.Outlined.AssignmentTurnedIn
                        ),
                        QuickActionUiModel(
                            titleRes = R.string.quick_action_roadmap_title,
                            subtitleRes = R.string.quick_action_roadmap_sub,
                            route = Routes.Roadmap.route,
                            icon = Icons.AutoMirrored.Rounded.AltRoute
                        ),
                        QuickActionUiModel(
                            titleRes = R.string.quick_action_resume_title,
                            subtitleRes = R.string.quick_action_resume_sub,
                            route = Routes.Resume.route,
                            icon = Icons.Outlined.Description
                        ),
                        QuickActionUiModel(
                            titleRes = R.string.quick_action_ai_title,
                            subtitleRes = R.string.quick_action_ai_sub,
                            route = Routes.Assistant.route,
                            icon = Icons.Outlined.AutoAwesome
                        ),
                        QuickActionUiModel(
                            titleRes = R.string.quick_action_jobs_title,
                            subtitleRes = R.string.quick_action_jobs_sub,
                            route = Routes.OpportunityList.route,
                            icon = Icons.Outlined.WorkOutline
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    quickActions.forEach { action ->
                        Surface(
                            onClick = { onNavigateToRoute(action.route) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .width(150.dp)
                                .height(130.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = action.icon,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = stringResource(action.titleRes),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Text(
                                    text = stringResource(action.subtitleRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // SECTION 2: DAILY ACTIVITY & STREAK TRACKER
                Text(
                    text = stringResource(R.string.daily_activity_header),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Box(
                                        modifier = Modifier.padding(6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.streak_label, dailyStreak.streakDays),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            Text(
                                text = stringResource(
                                    R.string.daily_goal_format,
                                    dailyStreak.dailyMinutesSpent,
                                    dailyStreak.dailyMinutesGoal
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Daily Progress Bar
                        val streakProgress = remember(dailyStreak) {
                            if (dailyStreak.dailyMinutesGoal > 0) {
                                (dailyStreak.dailyMinutesSpent.toFloat() / dailyStreak.dailyMinutesGoal).coerceIn(0f, 1f)
                            } else 0f
                        }
                        SPProgressBar(progress = streakProgress)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Day Chips (Mon - Sun)
                        val days = remember { listOf("M", "T", "W", "T", "F", "S", "S") }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            days.forEachIndexed { index, dayName ->
                                val isActive = dailyStreak.activeDays.getOrElse(index) { false }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.skillPilotColors.chipNeutral,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (isActive) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = dayName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Continue Learning Button
                        Surface(
                            onClick = { onNavigateToRoute(Routes.Learning.route) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp, horizontal = 16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.continue_learning_button),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // SECTION 3: AI CO-PILOT INSIGHT BANNER
                Text(
                    text = stringResource(R.string.ai_copilot_header),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Box(
                                    modifier = Modifier.padding(6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = aiInsight.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = aiInsight.insightText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = stringResource(R.string.chat_with_copilot_button),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(
                                    role = Role.Button,
                                    onClick = { onNavigateToRoute(Routes.Assistant.route) }
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // SECTION 4: YOUR TOP 3 GAPS
                Text(
                    text = stringResource(R.string.top_gaps_header),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() }
                )

                Spacer(modifier = Modifier.height(12.dp))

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

                Spacer(modifier = Modifier.height(24.dp))

                // SECTION 5: NEXT ROADMAP STEP BANNER
                if (nextStepTitle.isNotBlank()) {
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

                Spacer(modifier = Modifier.height(24.dp))

                // SECTION 6: VERIFIED SKILL PROOF
                if (skillMilestones.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.verified_skills_header),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { heading() }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        skillMilestones.forEach { milestone ->
                            Surface(
                                onClick = { onNavigateToRoute(Routes.Skills.route) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (milestone.isVerified) {
                                            Icon(
                                                imageVector = Icons.Outlined.Verified,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primaryContainer,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = milestone.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = milestone.level,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${milestone.score}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontFamily = RobotoMono,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // SECTION 7: RECOMMENDED OPPORTUNITY & ACTIVE APPLICATIONS
                Text(
                    text = stringResource(R.string.recommended_header),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() }
                )

                Spacer(modifier = Modifier.height(12.dp))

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

                if (activeApplicationsCount > 0) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        onClick = { onNavigateToRoute(Routes.MyApplications.route) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.skillPilotColors.chipNeutral,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.active_applications_banner, activeApplicationsCount),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(16.dp)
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
            recommendedOpportunityMatch = sample.recommendedOpportunityMatch,
            dailyStreak = sample.dailyStreak,
            aiInsight = sample.aiInsight,
            skillMilestones = sample.skillMilestones,
            activeApplicationsCount = sample.activeApplicationsCount
        )
    }
}
