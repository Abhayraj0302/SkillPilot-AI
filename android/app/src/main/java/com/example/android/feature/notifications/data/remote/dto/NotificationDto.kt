package com.example.android.feature.notifications.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class NotificationDto(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: String = "",
    val type: String = "SYSTEM",
    val isRead: Boolean = false,
    val actionRoute: String? = null
)
