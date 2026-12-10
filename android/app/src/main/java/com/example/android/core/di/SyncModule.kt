package com.example.android.core.di

import com.example.android.core.sync.SyncScheduler
import com.example.android.core.sync.ProfileAccountLifecycle
import com.example.android.core.sync.ProfileAccountLifecycleController
import com.example.android.core.sync.WorkManagerSyncScheduler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SyncModule {
    @Binds
    @Singleton
    abstract fun bindSyncScheduler(impl: WorkManagerSyncScheduler): SyncScheduler

    @Binds
    @Singleton
    abstract fun bindProfileAccountLifecycle(impl: ProfileAccountLifecycle): ProfileAccountLifecycleController
}