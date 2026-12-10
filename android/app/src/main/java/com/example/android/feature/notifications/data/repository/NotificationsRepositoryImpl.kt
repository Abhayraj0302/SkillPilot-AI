package com.example.android.feature.notifications.data.repository

import com.example.android.BuildConfig
import com.example.android.core.navigation.Routes
import com.example.android.feature.notifications.data.mapper.NotificationsMapper
import com.example.android.feature.notifications.data.remote.NotificationsApi
import com.example.android.feature.notifications.domain.model.Notification
import com.example.android.feature.notifications.domain.model.NotificationType
import com.example.android.feature.notifications.domain.repository.NotificationsRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationsRepositoryImpl @Inject constructor(
    private val api: NotificationsApi,
    private val mapper: NotificationsMapper
) : NotificationsRepository {

    private val localNotifications = if (BuildConfig.DEBUG) mutableListOf(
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
    ) else mutableListOf()

    override suspend fun getNotifications(): List<Notification> {
        val response = try {
            api.getNotifications()
        } catch (error: CancellationException) {
            throw error
        }
        check(response.success) { response.message ?: "Failed to load notifications" }
        val remoteList = response.data.orEmpty().map { mapper.mapToDomain(it) }
        if (remoteList.isEmpty() && BuildConfig.DEBUG && localNotifications.isNotEmpty()) {
            return localNotifications.toList()
        }
        localNotifications.clear()
        localNotifications.addAll(remoteList)
        return remoteList
    }

    override suspend fun markRead(id: String) {
        val response = api.markAsRead(id)
        check(response.success) { response.message ?: "Failed to mark notification as read" }
        updateLocal(id) { it.copy(isRead = true) }
    }

    override suspend fun markAllRead() {
        val response = api.markAllAsRead()
        check(response.success) { response.message ?: "Failed to mark notifications as read" }
        localNotifications.replaceAll { it.copy(isRead = true) }
    }

    override suspend fun deleteNotification(id: String) {
        val response = api.deleteNotification(id)
        check(response.success) { response.message ?: "Failed to delete notification" }
        localNotifications.removeAll { it.id == id }
    }

    override suspend fun clearAll() {
        val response = api.clearAllNotifications()
        check(response.success) { response.message ?: "Failed to clear notifications" }
        localNotifications.clear()
    }

    private fun updateLocal(id: String, update: (Notification) -> Notification) {
        val index = localNotifications.indexOfFirst { it.id == id }
        if (index >= 0) localNotifications[index] = update(localNotifications[index])
    }
}
