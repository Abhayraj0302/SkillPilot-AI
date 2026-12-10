package com.example.android.core.di

import android.content.Context
import androidx.room.Room
import com.example.android.core.database.AppDatabase
import com.example.android.feature.assistant.data.local.MessageDao
import com.example.android.feature.profile.data.local.PendingChangeDao
import com.example.android.feature.profile.data.local.ProfileDao
import com.example.android.feature.roadmap.data.local.RoadmapDao
import com.example.android.feature.skills.data.local.SkillDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "skillpilot.db"
        )
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_4_5,
                AppDatabase.MIGRATION_5_6
            )
            .build()
    }

    @Provides
    fun provideProfileDao(db: AppDatabase): ProfileDao {
        return db.profileDao()
    }

    @Provides
    fun provideSkillDao(db: AppDatabase): SkillDao {
        return db.skillDao()
    }

    @Provides
    fun provideRoadmapDao(db: AppDatabase): RoadmapDao {
        return db.roadmapDao()
    }

    @Provides
    fun provideMessageDao(db: AppDatabase): MessageDao {
        return db.messageDao()
    }

    @Provides
    fun providePendingChangeDao(db: AppDatabase): PendingChangeDao = db.pendingChangeDao()
}
