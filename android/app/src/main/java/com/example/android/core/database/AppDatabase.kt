package com.example.android.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.android.feature.assistant.data.local.MessageDao
import com.example.android.feature.assistant.data.local.MessageEntity
import com.example.android.feature.profile.data.local.PendingChangeDao
import com.example.android.feature.profile.data.local.PendingChangeEntity
import com.example.android.feature.profile.data.local.ProfileDao
import com.example.android.feature.profile.data.local.ProfileEntity
import com.example.android.feature.roadmap.data.local.RoadmapDao
import com.example.android.feature.roadmap.data.local.RoadmapEntity
import com.example.android.feature.skills.data.local.SkillDao
import com.example.android.feature.skills.data.local.SkillEntity

@Database(
    entities = [ProfileEntity::class, PendingChangeEntity::class, SkillEntity::class, RoadmapEntity::class, MessageEntity::class],
    version = 6,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun skillDao(): SkillDao
    abstract fun roadmapDao(): RoadmapDao
    abstract fun messageDao(): MessageDao
    abstract fun pendingChangeDao(): PendingChangeDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE profiles ADD COLUMN bio TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE profiles ADD COLUMN phone TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE profiles ADD COLUMN linkedinUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE profiles ADD COLUMN githubUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE profiles ADD COLUMN portfolioUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE profiles ADD COLUMN skills TEXT NOT NULL DEFAULT '[]'")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE profiles ADD COLUMN degree TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE profiles ADD COLUMN graduationYear TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE profiles ADD COLUMN serverVersion INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE profiles ADD COLUMN serverUpdatedAt TEXT")

                var legacyId = "legacy:1"
                var suffix = 0
                while (db.query("SELECT COUNT(*) FROM profiles WHERE id = ?", arrayOf(legacyId)).use { cursor ->
                        cursor.moveToFirst() && cursor.getInt(0) > 0
                    }
                ) {
                    suffix += 1
                    legacyId = "legacy:1:$suffix"
                }
                db.execSQL("UPDATE profiles SET id = ? WHERE id = ?", arrayOf(legacyId, "1"))
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE profiles ADD COLUMN localRevision INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE profiles ADD COLUMN localUpdatedAt INTEGER")
                db.execSQL("ALTER TABLE profiles ADD COLUMN lastSuccessfulRefreshAt INTEGER")
                db.execSQL("ALTER TABLE profiles ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'SYNCED'")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `sync_outbox` (
                        `operationId` TEXT NOT NULL,
                        `accountId` TEXT NOT NULL,
                        `entityType` TEXT NOT NULL,
                        `entityId` TEXT NOT NULL,
                        `operationType` TEXT NOT NULL,
                        `encryptedPayload` TEXT NOT NULL,
                        `baseServerVersion` INTEGER NOT NULL,
                        `localRevision` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `attemptCount` INTEGER NOT NULL,
                        `nextAttemptAt` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `lastError` TEXT,
                        PRIMARY KEY(`operationId`)
                    )""".trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_sync_outbox_accountId_status_nextAttemptAt` " +
                        "ON `sync_outbox` (`accountId`, `status`, `nextAttemptAt`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_sync_outbox_accountId_entityType_entityId_createdAt` " +
                        "ON `sync_outbox` (`accountId`, `entityType`, `entityId`, `createdAt`)"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE `profiles_new` (
                        `id` TEXT NOT NULL,
                        `fullName` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `bio` TEXT NOT NULL,
                        `phone` TEXT NOT NULL,
                        `linkedinUrl` TEXT NOT NULL,
                        `githubUrl` TEXT NOT NULL,
                        `portfolioUrl` TEXT NOT NULL,
                        `skills` TEXT NOT NULL,
                        `college` TEXT NOT NULL,
                        `branch` TEXT NOT NULL,
                        `yearOfStudy` TEXT NOT NULL,
                        `degree` TEXT NOT NULL,
                        `graduationYear` TEXT NOT NULL,
                        `cgpa` TEXT NOT NULL,
                        `targetRole` TEXT NOT NULL,
                        `resumeFileName` TEXT NOT NULL,
                        `resumeUri` TEXT,
                        `etag` TEXT,
                        `lastPulledAt` INTEGER,
                        PRIMARY KEY(`id`)
                    )""".trimIndent()
                )
                db.execSQL(
                    """INSERT INTO `profiles_new` (
                        `id`, `fullName`, `email`, `bio`, `phone`, `linkedinUrl`, `githubUrl`,
                        `portfolioUrl`, `skills`, `college`, `branch`, `yearOfStudy`, `degree`,
                        `graduationYear`, `cgpa`, `targetRole`, `resumeFileName`, `resumeUri`, `etag`, `lastPulledAt`
                    ) SELECT
                        `id`, `fullName`, `email`, `bio`, `phone`, `linkedinUrl`, `githubUrl`,
                        `portfolioUrl`, `skills`, `college`, `branch`, `yearOfStudy`, `degree`,
                        `graduationYear`, `cgpa`, `targetRole`, `resumeFileName`, `resumeUri`, NULL, `lastSuccessfulRefreshAt`
                    FROM `profiles`""".trimIndent()
                )
                db.execSQL("DROP TABLE `profiles`")
                db.execSQL("ALTER TABLE `profiles_new` RENAME TO `profiles`")
                db.execSQL("DROP TABLE IF EXISTS `sync_outbox`")
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `pending_change` (
                        `accountId` TEXT NOT NULL,
                        `entityType` TEXT NOT NULL,
                        `entityId` TEXT NOT NULL,
                        `field` TEXT NOT NULL,
                        `valueJson` TEXT NOT NULL,
                        `changeId` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `error` TEXT,
                        PRIMARY KEY(`accountId`, `entityType`, `entityId`, `field`)
                    )""".trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_pending_change_accountId_error_updatedAt` " +
                        "ON `pending_change` (`accountId`, `error`, `updatedAt`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_pending_change_accountId_entityType_entityId_updatedAt` " +
                        "ON `pending_change` (`accountId`, `entityType`, `entityId`, `updatedAt`)"
                )
            }
        }
    }
}
