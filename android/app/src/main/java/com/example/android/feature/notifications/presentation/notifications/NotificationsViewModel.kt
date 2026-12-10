package com.example.android.feature.notifications.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.feature.notifications.domain.model.NotificationCategory
import com.example.android.feature.notifications.domain.usecase.ClearNotificationsUseCase
import com.example.android.feature.notifications.domain.usecase.DeleteNotificationUseCase
import com.example.android.feature.notifications.domain.usecase.GetNotificationsUseCase
import com.example.android.feature.notifications.domain.usecase.MarkAllReadUseCase
import com.example.android.feature.notifications.domain.usecase.MarkReadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val markReadUseCase: MarkReadUseCase,
    private val markAllReadUseCase: MarkAllReadUseCase,
    private val deleteNotificationUseCase: DeleteNotificationUseCase,
    private val clearNotificationsUseCase: ClearNotificationsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState().withDerivedData())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val list = getNotificationsUseCase()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        notifications = list
                    ).withDerivedData()
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to load notifications"
                    )
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            try {
                val list = getNotificationsUseCase()
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        notifications = list
                    ).withDerivedData()
                }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        errorMessage = error.message ?: "Failed to refresh notifications"
                    )
                }
            }
        }
    }

    fun onCategorySelected(category: NotificationCategory) {
        _uiState.update { it.copy(selectedCategory = category).withDerivedData() }
    }

    fun markAsRead(id: String) {
        viewModelScope.launch {
            try {
                markReadUseCase(id)
                val updated = _uiState.value.notifications.map { notif ->
                    if (notif.id == id) notif.copy(isRead = true) else notif
                }
                _uiState.update { it.copy(notifications = updated).withDerivedData() }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                _uiState.update { it.copy(errorMessage = error.message ?: "Failed to mark notification as read") }
            }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            try {
                markAllReadUseCase()
                val updated = _uiState.value.notifications.map { it.copy(isRead = true) }
                _uiState.update { it.copy(notifications = updated).withDerivedData() }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                _uiState.update { it.copy(errorMessage = error.message ?: "Failed to mark notifications as read") }
            }
        }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch {
            try {
                deleteNotificationUseCase(id)
                val updated = _uiState.value.notifications.filter { it.id != id }
                _uiState.update { it.copy(notifications = updated).withDerivedData() }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                _uiState.update { it.copy(errorMessage = error.message ?: "Failed to delete notification") }
            }
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            try {
                clearNotificationsUseCase()
                _uiState.update { it.copy(notifications = emptyList()).withDerivedData() }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                _uiState.update { it.copy(errorMessage = error.message ?: "Failed to clear notifications") }
            }
        }
    }

    private fun NotificationsUiState.withDerivedData(): NotificationsUiState {
        val filtered = when (selectedCategory) {
            NotificationCategory.ALL -> notifications
            NotificationCategory.UNREAD -> notifications.filter { !it.isRead }
            NotificationCategory.CAREER -> notifications.filter {
                it.type == com.example.android.feature.notifications.domain.model.NotificationType.OPPORTUNITY ||
                    it.type == com.example.android.feature.notifications.domain.model.NotificationType.ROADMAP
            }
            NotificationCategory.SKILLS -> notifications.filter {
                it.type == com.example.android.feature.notifications.domain.model.NotificationType.SKILL ||
                    it.type == com.example.android.feature.notifications.domain.model.NotificationType.ASSESSMENT ||
                    it.type == com.example.android.feature.notifications.domain.model.NotificationType.LEARNING
            }
            NotificationCategory.SYSTEM -> notifications.filter {
                it.type == com.example.android.feature.notifications.domain.model.NotificationType.SYSTEM
            }
        }
        return copy(
            totalCount = notifications.size,
            unreadCount = notifications.count { !it.isRead },
            filteredNotifications = filtered
        )
    }
}
