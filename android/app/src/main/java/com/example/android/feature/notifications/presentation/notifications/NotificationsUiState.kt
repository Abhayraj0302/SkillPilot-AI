package com.example.android.feature.notifications.presentation.notifications

import com.example.android.feature.notifications.domain.model.Notification
import com.example.android.feature.notifications.domain.model.NotificationCategory

data class NotificationsUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val notifications: List<Notification> = emptyList(),
    val selectedCategory: NotificationCategory = NotificationCategory.ALL,
    val totalCount: Int = 0,
    val unreadCount: Int = 0,
    val filteredNotifications: List<Notification> = emptyList()
)
