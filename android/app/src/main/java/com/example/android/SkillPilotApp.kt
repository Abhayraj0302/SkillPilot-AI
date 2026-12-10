package com.example.android

import android.app.Application
import android.os.StrictMode
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.android.core.di.ApplicationScope
import com.example.android.core.sync.ProfileAccountLifecycle
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class SkillPilotApp : Application(), Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var profileAccountLifecycle: ProfileAccountLifecycle

    @Inject
    @field:ApplicationScope
    lateinit var applicationScope: CoroutineScope

    private var profileRefreshJob: Job? = null
    private val foregroundObserver = object : DefaultLifecycleObserver {
        override fun onStart(owner: LifecycleOwner) {
            profileRefreshJob?.cancel()
            profileRefreshJob = applicationScope.launch {
                while (isActive) {
                    try {
                        profileAccountLifecycle.onForegrounded()
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: Exception) {
                        Log.w(TAG, "Foreground profile refresh failed", error)
                    }
                    delay(PROFILE_PULL_INTERVAL_MILLIS)
                }
            }
        }

        override fun onStop(owner: LifecycleOwner) {
            profileRefreshJob?.cancel()
            profileRefreshJob = null
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
    override fun onCreate() {
        super.onCreate()
        ProcessLifecycleOwner.get().lifecycle.addObserver(foregroundObserver)
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectDiskReads()
                    .detectDiskWrites()
                    .detectNetwork()
                    .penaltyLog()
                    .build()
            )
            StrictMode.setVmPolicy(
                StrictMode.VmPolicy.Builder()
                    .detectLeakedSqlLiteObjects()
                    .detectLeakedClosableObjects()
                    .penaltyLog()
                    .build()
            )
            Log.d("SkillPilotApp", "API Base URL: ${BuildConfig.API_BASE_URL}")
        }
    }

    override fun onTerminate() {
        profileRefreshJob?.cancel()
        super.onTerminate()
    }

    private companion object {
        const val PROFILE_PULL_INTERVAL_MILLIS = 5 * 60 * 1000L
        const val TAG = "SkillPilotApp"
    }
}
