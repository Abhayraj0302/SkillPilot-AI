package com.example.android.feature.settings.data.repository

import com.example.android.core.datastore.TokenManager
import com.example.android.core.network.executeApiCall
import com.example.android.core.sync.ProfileAccountLifecycleController
import com.example.android.feature.settings.data.remote.SettingsApi
import com.example.android.feature.settings.domain.model.AccountDeletionResult
import com.example.android.feature.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val api: SettingsApi,
    private val tokenManager: TokenManager,
    private val profileAccountLifecycle: ProfileAccountLifecycleController
) : SettingsRepository {
    override suspend fun exportData() {}

    override suspend fun deleteAccount(): AccountDeletionResult {
        val accountId = tokenManager.userId.firstOrNull()?.takeIf(String::isNotBlank)
            ?: throw IllegalStateException("The active account could not be identified.")
        val response = executeApiCall { api.deleteAccount() }
        if (!response.deleted) throw IllegalStateException("The server did not confirm account deletion.")

        val localDataPurged = withContext(NonCancellable) {
            var purgeSucceeded = true
            try {
                profileAccountLifecycle.purgeAccount(accountId)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                purgeSucceeded = false
            }
            try {
                tokenManager.clearTokens()
            } catch (_: Exception) {
                purgeSucceeded = false
            }
            purgeSucceeded
        }
        return AccountDeletionResult(localDataPurged = localDataPurged)
    }
}
