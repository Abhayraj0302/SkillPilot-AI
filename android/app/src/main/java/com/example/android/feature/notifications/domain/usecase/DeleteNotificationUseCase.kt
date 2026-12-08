package com.example.android.feature.notifications.domain.usecase

import com.example.android.feature.notifications.domain.repository.NotificationsRepository
import javax.inject.Inject

class DeleteNotificationUseCase @Inject constructor(
    private val repository: NotificationsRepository
) {
    suspend operator fun invoke(id: String) {
        repository.deleteNotification(id)
    }
}
