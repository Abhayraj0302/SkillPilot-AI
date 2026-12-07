package com.example.android.feature.auth.presentation.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.core.datastore.TokenManager
import com.example.android.core.network.ApiException
import com.example.android.core.network.SessionEvent
import com.example.android.core.network.SessionManager
import com.example.android.feature.auth.domain.usecase.GetCurrentUserUseCase
import com.example.android.feature.auth.domain.usecase.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SessionState {
    data object Authenticated : SessionState
    data object LoggedOut : SessionState
}

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val tokenManager: TokenManager,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _sessionState = MutableStateFlow<SessionState>(SessionState.Authenticated)
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.sessionEvents.collect { event ->
                when (event) {
                    SessionEvent.SessionExpired -> {
                        tokenManager.clearTokens()
                        _sessionState.value = SessionState.LoggedOut
                    }
                }
            }
        }
    }

    fun validateSessionOnStart() {
        viewModelScope.launch {
            val token = tokenManager.accessToken.firstOrNull()
            if (!token.isNullOrEmpty()) {
                try {
                    getCurrentUserUseCase()
                } catch (e: ApiException) {
                    if (e.httpStatus == 401) {
                        tokenManager.clearTokens()
                        sessionManager.emitSessionExpired()
                    }
                } catch (_: Exception) {
                    // Offline start or non-401 error: keep user signed in
                }
            }
        }
    }

    fun logout(onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                logoutUseCase()
            } catch (_: Exception) {
                // Best effort logout, tokens cleared in LogoutUseCase
            } finally {
                _sessionState.value = SessionState.LoggedOut
                onSuccess()
            }
        }
    }
}
