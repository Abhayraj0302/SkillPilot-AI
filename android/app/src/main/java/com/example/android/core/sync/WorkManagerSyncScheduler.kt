package com.example.android.core.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkManagerSyncScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) : SyncScheduler {
    override fun enqueue(accountId: String) {
        val request = OneTimeWorkRequestBuilder<ProfileSyncWorker>()
            .setInputData(workDataOf(ProfileSyncWorker.ACCOUNT_ID_KEY to accountId))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, MIN_BACKOFF_MILLIS, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "$UNIQUE_WORK_PREFIX$accountId",
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            request
        )
    }

    override fun cancel(accountId: String) {
        WorkManager.getInstance(context).cancelUniqueWork("$UNIQUE_WORK_PREFIX$accountId")
    }

    private companion object {
        const val UNIQUE_WORK_PREFIX = "sync-"
        const val MIN_BACKOFF_MILLIS = 10_000L
    }
}