package com.example.android.feature.notifications.presentation.notifications

import com.example.android.feature.notifications.domain.model.Notification
import com.example.android.feature.notifications.domain.model.NotificationCategory
import com.example.android.feature.notifications.domain.model.NotificationType
import com.example.android.feature.notifications.domain.repository.NotificationsRepository
import com.example.android.feature.notifications.domain.usecase.ClearNotificationsUseCase
import com.example.android.feature.notifications.domain.usecase.DeleteNotificationUseCase
import com.example.android.feature.notifications.domain.usecase.GetNotificationsUseCase
import com.example.android.feature.notifications.domain.usecase.MarkAllReadUseCase
import com.example.android.feature.notifications.domain.usecase.MarkReadUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationsViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    private class FakeNotificationsRepository : NotificationsRepository {
        val notifications = mutableListOf(
            Notification("1", "Career", "New role", "Now", NotificationType.OPPORTUNITY, false),
            Notification("2", "Skill", "Assessment ready", "Now", NotificationType.ASSESSMENT, false),
            Notification("3", "System", "Welcome", "Yesterday", NotificationType.SYSTEM, true)
        )
        var shouldFail = false

        override suspend fun getNotifications(): List<Notification> {
            if (shouldFail) throw IllegalStateException("Network unavailable")
            return notifications.toList()
        }

        override suspend fun markRead(id: String) {
            val index = notifications.indexOfFirst { it.id == id }
            if (index >= 0) notifications[index] = notifications[index].copy(isRead = true)
        }

        override suspend fun markAllRead() {
            notifications.replaceAll { it.copy(isRead = true) }
        }

        override suspend fun deleteNotification(id: String) {
            notifications.removeAll { it.id == id }
        }

        override suspend fun clearAll() {
            notifications.clear()
        }
    }

    private lateinit var repository: FakeNotificationsRepository
    private lateinit var viewModel: NotificationsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeNotificationsRepository()
        viewModel = NotificationsViewModel(
            GetNotificationsUseCase(repository),
            MarkReadUseCase(repository),
            MarkAllReadUseCase(repository),
            DeleteNotificationUseCase(repository),
            ClearNotificationsUseCase(repository)
        )
        dispatcher.scheduler.runCurrent()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun categoryFiltersAndCountsAreComputedBeforeUiStateEmission() {
        assertEquals(3, viewModel.uiState.value.totalCount)
        assertEquals(2, viewModel.uiState.value.unreadCount)
        assertEquals(3, viewModel.uiState.value.filteredNotifications.size)

        viewModel.onCategorySelected(NotificationCategory.CAREER)
        assertEquals(listOf("1"), viewModel.uiState.value.filteredNotifications.map { it.id })

        viewModel.onCategorySelected(NotificationCategory.UNREAD)
        assertEquals(listOf("1", "2"), viewModel.uiState.value.filteredNotifications.map { it.id })
    }

    @Test
    fun loadFailureIsVisibleInsteadOfBeingPresentedAsEmptyData() {
        repository.shouldFail = true

        viewModel.refresh()
        dispatcher.scheduler.runCurrent()

        assertEquals("Network unavailable", viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.notifications.isNotEmpty())
    }
}