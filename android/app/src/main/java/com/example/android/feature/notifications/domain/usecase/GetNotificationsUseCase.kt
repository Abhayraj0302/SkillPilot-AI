package com.example.android.feature.notifications.domain.usecase

import com.example.android.feature.notifications.domain.repository.NotificationsRepository
import javax.inject.Inject

class GetNotificationsUseCase @Inject constructor(
    private val repository: NotificationsRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
