package com.example.android.feature.notifications.domain.model

data class Notification(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: String = "",
    val type: NotificationType = NotificationType.SYSTEM,
    val isRead: Boolean = false,
    val actionRoute: String? = null
)
