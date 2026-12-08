package com.example.android.feature.notifications.domain.repository

import com.example.android.feature.notifications.domain.model.Notification

interface NotificationsRepository {
    suspend fun getNotifications(): List<Notification>
    suspend fun markRead(id: String)
    suspend fun markAllRead()
    suspend fun deleteNotification(id: String)
    suspend fun clearAll()
}
