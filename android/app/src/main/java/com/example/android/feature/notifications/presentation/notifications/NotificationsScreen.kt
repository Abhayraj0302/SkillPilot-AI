package com.example.android.feature.notifications.presentation.notifications

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Refresh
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.android.R
import com.example.android.core.navigation.Routes
import com.example.android.core.ui.components.EmptyState
import com.example.android.core.ui.components.ErrorView
import com.example.android.core.ui.components.SkeletonBlock
import com.example.android.core.ui.theme.SkillPilotTheme
import com.example.android.core.ui.theme.Spacing
import com.example.android.feature.notifications.domain.model.Notification
import com.example.android.feature.notifications.domain.model.NotificationCategory
import com.example.android.feature.notifications.domain.model.NotificationType
import com.example.android.feature.notifications.presentation.notifications.components.NotificationHeaderCard
import com.example.android.feature.notifications.presentation.notifications.components.NotificationItemCard

@Composable
fun NotificationsScreen(
    modifier: Modifier = Modifier,
    viewModel: NotificationsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NotificationsScreenContent(
        uiState = uiState,
        onBackClick = onNavigateBack,
        onRefreshClick = viewModel::refresh,
        onCategorySelect = viewModel::onCategorySelected,
        onNotificationClick = { notification ->
            viewModel.markAsRead(notification.id)
            notification.actionRoute?.let { route ->
                if (route.isNotBlank()) {
                    onNavigateToRoute(route)
                }
            }
        },
        onDeleteNotification = viewModel::deleteNotification,
        onMarkAllReadClick = viewModel::markAllAsRead,
        onClearAllClick = viewModel::clearAll,
        onRetryClick = viewModel::loadNotifications,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreenContent(
    uiState: NotificationsUiState,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onRefreshClick: () -> Unit = {},
    onCategorySelect: (NotificationCategory) -> Unit = {},
    onNotificationClick: (Notification) -> Unit = {},
    onDeleteNotification: (String) -> Unit = {},
    onMarkAllReadClick: () -> Unit = {},
    onClearAllClick: () -> Unit = {},
    onRetryClick: () -> Unit = {}
) {
    val filteredNotifications = remember(uiState.notifications, uiState.selectedCategory) {
        uiState.filteredNotifications
    }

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
                        text = stringResource(R.string.notification_screen_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )

                    Surface(
                        onClick = onRefreshClick,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .size(42.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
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
        LazyColumn(
            contentPadding = PaddingValues(
                start = Spacing.xl,
                end = Spacing.xl,
                top = innerPadding.calculateTopPadding() + Spacing.sm,
                bottom = innerPadding.calculateBottomPadding() + Spacing.xl
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(key = "header") {
                Column {
                    // Main Headline
                    Text(
                        text = stringResource(R.string.notifications_headline),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Subtitle
                    Text(
                        text = stringResource(R.string.notifications_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Metric Counters & Actions Card
                    NotificationHeaderCard(
                        unreadCount = uiState.unreadCount,
                        totalCount = uiState.totalCount,
                        onMarkAllReadClick = onMarkAllReadClick,
                        onClearAllClick = onClearAllClick
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Category Filter Chips Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NotificationCategory.entries.forEach { category ->
                            val isSelected = category == uiState.selectedCategory
                            FilterChip(
                                selected = isSelected,
                                onClick = { onCategorySelect(category) },
                                label = { Text(text = category.label) },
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
                }
            }

            // Content States
            when {
                uiState.isLoading -> {
                    items(
                        count = 4,
                        key = { "skeleton_$it" }
                    ) {
                        SkeletonBlock(
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        )
                    }
                }

                uiState.errorMessage != null -> {
                    item(key = "error") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorView(
                                message = uiState.errorMessage,
                                onRetry = onRetryClick
                            )
                        }
                    }
                }

                filteredNotifications.isEmpty() -> {
                    item(key = "empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyState(
                                message = stringResource(R.string.no_notifications_message)
                            )
                        }
                    }
                }

                else -> {
                    items(
                        items = filteredNotifications,
                        key = { it.id }
                    ) { notification ->
                        NotificationItemCard(
                            notification = notification,
                            onClick = { onNotificationClick(notification) },
                            onDeleteClick = { onDeleteNotification(notification.id) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Notifications Screen Success", showBackground = true, showSystemUi = true)
@Composable
fun NotificationsScreenSuccessPreview() {
    SkillPilotTheme {
        NotificationsScreenContent(
            uiState = NotificationsUiState(
                notifications = listOf(
                    Notification(
                        id = "1",
                        title = "New Opportunity Match!",
                        message = "Junior Android Developer at TechPulse Labs matches 94% of your verified skills.",
                        timestamp = "10 mins ago",
                        type = NotificationType.OPPORTUNITY,
                        isRead = false,
                        actionRoute = Routes.OpportunityList.route
                    ),
                    Notification(
                        id = "2",
                        title = "Skill Verified",
                        message = "Your Jetpack Compose skill evidence was verified.",
                        timestamp = "1 hour ago",
                        type = NotificationType.SKILL,
                        isRead = false,
                        actionRoute = Routes.Skills.route
                    ),
                    Notification(
                        id = "3",
                        title = "Roadmap Progress Unlocked",
                        message = "Week 2 of your Mobile Architect roadmap is ready.",
                        timestamp = "Yesterday",
                        type = NotificationType.ROADMAP,
                        isRead = true,
                        actionRoute = Routes.Roadmap.route
                    )
                )
            )
        )
    }
}

@Preview(name = "Notifications Screen Loading", showBackground = true, showSystemUi = true)
@Composable
fun NotificationsScreenLoadingPreview() {
    SkillPilotTheme {
        NotificationsScreenContent(
            uiState = NotificationsUiState(isLoading = true)
        )
    }
}

@Preview(name = "Notifications Screen Empty", showBackground = true, showSystemUi = true)
@Composable
fun NotificationsScreenEmptyPreview() {
    SkillPilotTheme {
        NotificationsScreenContent(
            uiState = NotificationsUiState(notifications = emptyList())
        )
    }
}
