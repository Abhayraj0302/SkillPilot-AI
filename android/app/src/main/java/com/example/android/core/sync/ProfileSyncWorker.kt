package com.example.android.core.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.android.core.datastore.TokenManager
import com.example.android.core.network.ApiException
import com.example.android.feature.profile.domain.repository.ProfileRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.firstOrNull

@HiltWorker
class ProfileSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParameters: WorkerParameters,
    private val profileRepository: ProfileRepository,
    private val tokenManager: TokenManager
) : CoroutineWorker(appContext, workerParameters) {
    override suspend fun doWork(): Result {
        val accountId = inputData.getString(ACCOUNT_ID_KEY)?.takeIf(String::isNotBlank) ?: return Result.failure()
        if (tokenManager.userId.firstOrNull() != accountId || tokenManager.accessToken.firstOrNull().isNullOrBlank()) {
            return Result.success()
        }

        return try {
            if (profileRepository.synchronizePendingChanges(accountId)) {
                Result.retry()
            } else {
                profileRepository.refreshProfile()
                Result.success()
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: IOException) {
            Result.retry()
        } catch (error: ApiException) {
            if (error.httpStatus == 401 || error.httpStatus == 408 || error.httpStatus == 429 || error.httpStatus >= 500) {
                Result.retry()
            } else {
                throw error
            }
        }
    }

    companion object {
        const val ACCOUNT_ID_KEY = "accountId"
    }
}