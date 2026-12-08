package com.example.android.feature.notifications.domain.usecase

import com.example.android.feature.notifications.domain.model.Notification
import com.example.android.feature.notifications.domain.repository.NotificationsRepository
import javax.inject.Inject

class GetNotificationsUseCase @Inject constructor(
    private val repository: NotificationsRepository
) {
    suspend operator fun invoke(): List<Notification> {
        return repository.getNotifications()
    }
}
