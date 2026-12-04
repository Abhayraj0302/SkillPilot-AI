package com.example.android.feature.notifications.domain.repository

import com.example.android.feature.notifications.domain.model.Notification

interface NotificationsRepository {
    suspend fun getNotifications(): List<Notification>
    suspend fun markRead(id: String)
}
