package com.example.android.feature.notifications.data.mapper

import com.example.android.feature.notifications.data.remote.dto.NotificationDto
import com.example.android.feature.notifications.domain.model.Notification
import com.example.android.feature.notifications.domain.model.NotificationType
import javax.inject.Inject

class NotificationsMapper @Inject constructor() {

    fun mapToDomain(dto: NotificationDto): Notification {
        val mappedType = try {
            NotificationType.valueOf(dto.type.uppercase())
        } catch (e: Exception) {
            NotificationType.SYSTEM
        }

        return Notification(
            id = dto.id,
            title = dto.title,
            message = dto.message,
            timestamp = dto.timestamp,
            type = mappedType,
            isRead = dto.isRead,
            actionRoute = dto.actionRoute
        )
    }

    fun mapToDto(domain: Notification): NotificationDto {
        return NotificationDto(
            id = domain.id,
            title = domain.title,
            message = domain.message,
            timestamp = domain.timestamp,
            type = domain.type.name,
            isRead = domain.isRead,
            actionRoute = domain.actionRoute
        )
    }
}
