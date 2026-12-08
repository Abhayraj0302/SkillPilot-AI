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

    private val _uiState = MutableStateFlow(NotificationsUiState())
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
                    )
                }
            } catch (e: Exception) {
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
                    )
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun onCategorySelected(category: NotificationCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun markAsRead(id: String) {
        viewModelScope.launch {
            markReadUseCase(id)
            val updated = _uiState.value.notifications.map { notif ->
                if (notif.id == id) notif.copy(isRead = true) else notif
            }
            _uiState.update { it.copy(notifications = updated) }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            markAllReadUseCase()
            val updated = _uiState.value.notifications.map { it.copy(isRead = true) }
            _uiState.update { it.copy(notifications = updated) }
        }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch {
            deleteNotificationUseCase(id)
            val updated = _uiState.value.notifications.filter { it.id != id }
            _uiState.update { it.copy(notifications = updated) }
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            clearNotificationsUseCase()
            _uiState.update { it.copy(notifications = emptyList()) }
        }
    }
}
