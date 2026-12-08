package com.example.android.feature.notifications.presentation.notifications

import com.example.android.feature.notifications.domain.model.Notification
import com.example.android.feature.notifications.domain.model.NotificationCategory
import com.example.android.feature.notifications.domain.model.NotificationType

data class NotificationsUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val notifications: List<Notification> = emptyList(),
    val selectedCategory: NotificationCategory = NotificationCategory.ALL
) {
    val totalCount: Int
        get() = notifications.size

    val unreadCount: Int
        get() = notifications.count { !it.isRead }

    val filteredNotifications: List<Notification>
        get() = when (selectedCategory) {
            NotificationCategory.ALL -> notifications
            NotificationCategory.UNREAD -> notifications.filter { !it.isRead }
            NotificationCategory.CAREER -> notifications.filter {
                it.type == NotificationType.OPPORTUNITY || it.type == NotificationType.ROADMAP
            }
            NotificationCategory.SKILLS -> notifications.filter {
                it.type == NotificationType.SKILL || it.type == NotificationType.ASSESSMENT || it.type == NotificationType.LEARNING
            }
            NotificationCategory.SYSTEM -> notifications.filter {
                it.type == NotificationType.SYSTEM
            }
        }
}
