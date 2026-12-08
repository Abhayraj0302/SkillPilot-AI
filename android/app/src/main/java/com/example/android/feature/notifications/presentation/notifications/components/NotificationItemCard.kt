package com.example.android.feature.notifications.presentation.notifications.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.android.R
import com.example.android.core.ui.theme.NotifAssessmentIconBg
import com.example.android.core.ui.theme.NotifAssessmentIconTint
import com.example.android.core.ui.theme.NotifLearningIconBg
import com.example.android.core.ui.theme.NotifLearningIconTint
import com.example.android.core.ui.theme.NotifOpportunityIconBg
import com.example.android.core.ui.theme.NotifOpportunityIconTint
import com.example.android.core.ui.theme.NotifRoadmapIconBg
import com.example.android.core.ui.theme.NotifRoadmapIconTint
import com.example.android.core.ui.theme.NotifSkillIconBg
import com.example.android.core.ui.theme.NotifSkillIconTint
import com.example.android.core.ui.theme.NotifSystemIconBg
import com.example.android.core.ui.theme.NotifSystemIconTint
import com.example.android.core.ui.theme.RobotoMono
import com.example.android.core.ui.theme.UnreadNotificationBackground
import com.example.android.feature.notifications.domain.model.Notification
import com.example.android.feature.notifications.domain.model.NotificationType

@Composable
fun NotificationItemCard(
    notification: Notification,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, iconTint, iconBg) = getNotificationTypeStyle(notification.type)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (notification.isRead) {
            MaterialTheme.colorScheme.surface
        } else {
            UnreadNotificationBackground
        },
        tonalElevation = if (notification.isRead) 0.dp else 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Icon Container
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(iconBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Content
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = notification.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (notification.isRead) FontWeight.Normal else FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        if (!notification.isRead) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = notification.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = notification.timestamp,
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = RobotoMono,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )

                        if (!notification.actionRoute.isNullOrEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { onClick() }
                            ) {
                                Text(
                                    text = stringResource(R.string.notification_action_view),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                // Delete Action Button
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.notification_dismiss),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun getNotificationTypeStyle(type: NotificationType): Triple<ImageVector, Color, Color> {
    return when (type) {
        NotificationType.OPPORTUNITY -> Triple(
            Icons.Outlined.WorkOutline,
            NotifOpportunityIconTint,
            NotifOpportunityIconBg
        )
        NotificationType.SKILL -> Triple(
            Icons.Outlined.Verified,
            NotifSkillIconTint,
            NotifSkillIconBg
        )
        NotificationType.ASSESSMENT -> Triple(
            Icons.Outlined.AssignmentTurnedIn,
            NotifAssessmentIconTint,
            NotifAssessmentIconBg
        )
        NotificationType.ROADMAP -> Triple(
            Icons.Outlined.Timeline,
            NotifRoadmapIconTint,
            NotifRoadmapIconBg
        )
        NotificationType.LEARNING -> Triple(
            Icons.Outlined.School,
            NotifLearningIconTint,
            NotifLearningIconBg
        )
        NotificationType.SYSTEM -> Triple(
            Icons.Outlined.Notifications,
            NotifSystemIconTint,
            NotifSystemIconBg
        )
    }
}
