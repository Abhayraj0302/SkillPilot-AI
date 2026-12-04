package com.example.android.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.android.feature.assistant.data.local.MessageDao
import com.example.android.feature.assistant.data.local.MessageEntity
import com.example.android.feature.profile.data.local.ProfileDao
import com.example.android.feature.profile.data.local.ProfileEntity
import com.example.android.feature.roadmap.data.local.RoadmapDao
import com.example.android.feature.roadmap.data.local.RoadmapEntity
import com.example.android.feature.skills.data.local.SkillDao
import com.example.android.feature.skills.data.local.SkillEntity

@Database(
    entities = [ProfileEntity::class, SkillEntity::class, RoadmapEntity::class, MessageEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun skillDao(): SkillDao
    abstract fun roadmapDao(): RoadmapDao
    abstract fun messageDao(): MessageDao
}
