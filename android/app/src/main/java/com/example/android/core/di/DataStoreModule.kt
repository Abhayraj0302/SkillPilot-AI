package com.example.android.core.di

import android.content.Context
import com.example.android.core.datastore.TokenManager
import com.example.android.core.datastore.TokenManagerImpl
import com.example.android.core.datastore.UserPrefs
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun provideTokenManager(
        @ApplicationContext context: Context
    ): TokenManager = TokenManagerImpl(context)

    @Provides
    @Singleton
    fun provideUserPrefs(
        @ApplicationContext context: Context
    ): UserPrefs = UserPrefs(context)
}
