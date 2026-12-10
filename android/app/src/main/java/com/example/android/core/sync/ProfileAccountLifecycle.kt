package com.example.android.core.sync

import com.example.android.core.datastore.TokenManager
import com.example.android.feature.profile.data.local.PendingChangeDao
import com.example.android.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileAccountLifecycle @Inject constructor(
    private val tokenManager: TokenManager,
    private val pendingChangeDao: PendingChangeDao,
    private val profileRepository: ProfileRepository,
    private val syncScheduler: SyncScheduler
) : ProfileAccountLifecycleController {
    override suspend fun onApplicationStarted() {
        val accountId = tokenManager.userId.firstOrNull()?.takeIf(String::isNotBlank)
        if (accountId != null) onForegrounded()
    }

    override suspend fun onAuthenticated(accountId: String) {
        if (tokenManager.userId.firstOrNull() != accountId) return
        if (pendingChangeDao.hasReady(accountId)) syncScheduler.enqueue(accountId)
        profileRepository.refreshProfile()
    }

    override suspend fun onForegrounded() {
        val accountId = tokenManager.userId.firstOrNull()?.takeIf(String::isNotBlank) ?: return
        if (pendingChangeDao.hasReady(accountId)) syncScheduler.enqueue(accountId)
        profileRepository.refreshProfile()
    }

    override suspend fun purgeAccount(accountId: String) {
        profileRepository.deleteAccountData(accountId)
    }
}

interface ProfileAccountLifecycleController {
    suspend fun onApplicationStarted()
    suspend fun onAuthenticated(accountId: String)
    suspend fun onForegrounded()
    suspend fun purgeAccount(accountId: String)
}