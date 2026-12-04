package com.example.android.feature.notifications.data.repository

import com.example.android.feature.notifications.data.remote.NotificationsApi
import com.example.android.feature.notifications.domain.model.Notification
import com.example.android.feature.notifications.domain.repository.NotificationsRepository
import javax.inject.Inject

class NotificationsRepositoryImpl @Inject constructor(
    private val api: NotificationsApi
) : NotificationsRepository {
    override suspend fun getNotifications(): List<Notification> = emptyList()
    override suspend fun markRead(id: String) {}
}
