package com.example.android.feature.notifications.domain.usecase

import com.example.android.feature.notifications.domain.repository.NotificationsRepository
import javax.inject.Inject

class MarkReadUseCase @Inject constructor(
    private val repository: NotificationsRepository
) {
    suspend operator fun invoke(id: String) {
        repository.markRead(id)
    }
}
