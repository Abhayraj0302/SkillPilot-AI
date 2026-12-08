package com.example.android.feature.notifications.data.repository

import com.example.android.core.navigation.Routes
import com.example.android.feature.notifications.data.mapper.NotificationsMapper
import com.example.android.feature.notifications.data.remote.NotificationsApi
import com.example.android.feature.notifications.domain.model.Notification
import com.example.android.feature.notifications.domain.model.NotificationType
import com.example.android.feature.notifications.domain.repository.NotificationsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationsRepositoryImpl @Inject constructor(
    private val api: NotificationsApi,
    private val mapper: NotificationsMapper
) : NotificationsRepository {

    private val localNotifications = mutableListOf(
        Notification(
            id = "notif_1",
            title = "New Opportunity Match!",
            message = "Junior Android Developer at TechPulse Labs matches 94% of your verified skills.",
            timestamp = "10 mins ago",
            type = NotificationType.OPPORTUNITY,
            isRead = false,
            actionRoute = Routes.OpportunityList.route
        ),
        Notification(
            id = "notif_2",
            title = "Skill Verified",
            message = "Your Jetpack Compose skill evidence from 'TaskManager App' project was verified.",
            timestamp = "1 hour ago",
            type = NotificationType.SKILL,
            isRead = false,
            actionRoute = Routes.Skills.route
        ),
        Notification(
            id = "notif_3",
            title = "Skill Assessment Ready",
            message = "Take the Kotlin Coroutines & Flow quiz to boost your readiness score.",
            timestamp = "3 hours ago",
            type = NotificationType.ASSESSMENT,
            isRead = false,
            actionRoute = Routes.AssessmentList.route
        ),
        Notification(
            id = "notif_4",
            title = "Roadmap Progress Unlocked",
            message = "Week 2: State Management & Architecture is ready in your career roadmap.",
            timestamp = "Yesterday",
            type = NotificationType.ROADMAP,
            isRead = true,
            actionRoute = Routes.Roadmap.route
        ),
        Notification(
            id = "notif_5",
            title = "Recommended Learning",
            message = "Check out 'Advanced Material Design 3 for Wear OS & Android' article.",
            timestamp = "2 days ago",
            type = NotificationType.LEARNING,
            isRead = true,
            actionRoute = Routes.Learning.route
        ),
        Notification(
            id = "notif_6",
            title = "Profile Setup Complete",
            message = "Welcome to SkillPilot AI! Your target role and academic records are synced.",
            timestamp = "3 days ago",
            type = NotificationType.SYSTEM,
            isRead = true,
            actionRoute = null
        )
    )

    override suspend fun getNotifications(): List<Notification> {
        return try {
            val response = api.getNotifications()
            if (response.success && response.data != null && response.data.isNotEmpty()) {
                val remoteList = response.data.map { mapper.mapToDomain(it) }
                localNotifications.clear()
                localNotifications.addAll(remoteList)
                remoteList
            } else {
                localNotifications.toList()
            }
        } catch (e: Exception) {
            localNotifications.toList()
        }
    }

    override suspend fun markRead(id: String) {
        val index = localNotifications.indexOfFirst { it.id == id }
        if (index != -1) {
            localNotifications[index] = localNotifications[index].copy(isRead = true)
        }
        try {
            api.markAsRead(id)
        } catch (_: Exception) {}
    }

    override suspend fun markAllRead() {
        for (i in localNotifications.indices) {
            localNotifications[i] = localNotifications[i].copy(isRead = true)
        }
        try {
            api.markAllAsRead()
        } catch (_: Exception) {}
    }

    override suspend fun deleteNotification(id: String) {
        localNotifications.removeAll { it.id == id }
        try {
            api.deleteNotification(id)
        } catch (_: Exception) {}
    }

    override suspend fun clearAll() {
        localNotifications.clear()
        try {
            api.clearAllNotifications()
        } catch (_: Exception) {}
    }
}
