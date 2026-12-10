package com.example.android.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.room.migration.AutoMigrationSpec
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseMigrationTest {
    @get:Rule
    val migrationHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList<AutoMigrationSpec>(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migrationFromVersionFivePreservesProfileAndReplacesOutbox() {
        val databaseName = "profile-migration-v5-v6"
        val database = migrationHelper.createDatabase(databaseName, 5)
        database.execSQL(
            """INSERT INTO profiles (
                id, fullName, email, bio, phone, linkedinUrl, githubUrl, portfolioUrl, skills,
                college, branch, yearOfStudy, degree, graduationYear, cgpa, targetRole, resumeFileName,
                resumeUploadedDate, isResumeVerified, resumeUri, serverVersion,
                serverUpdatedAt, localRevision, localUpdatedAt, lastSuccessfulRefreshAt, syncStatus
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""".trimIndent(),
            arrayOf<Any?>(
                "user-4", "Student", "student@example.com", "bio", "phone", "linkedin", "github",
                "portfolio", "[]", "Example College", "CS", "Semester 4", "B.Tech", "2027",
                "8.0", "Engineer", "resume.pdf", "2026-01-01", 0, "content://resume/1", 3,
                "2026-01-01T00:00:00Z", 2, 1_767_225_600_000L, 1_767_225_600_000L, "SYNCED"
            )
        )
        database.execSQL(
            """INSERT INTO sync_outbox (
                operationId, accountId, entityType, entityId, operationType, encryptedPayload,
                baseServerVersion, localRevision, createdAt, attemptCount, nextAttemptAt, status, lastError
            ) VALUES ('old-op', 'user-4', 'PROFILE', 'user-4', 'UPDATE_PROFILE', 'old', 3, 2, 1, 0, 0, 'PENDING', NULL)"""
        )
        database.close()

        val migrated = migrationHelper.runMigrationsAndValidate(
            databaseName,
            6,
            true,
            AppDatabase.MIGRATION_5_6
        )

        migrated.query(
            "SELECT id, fullName, bio, college, degree, resumeFileName, resumeUri, lastPulledAt " +
                "FROM profiles WHERE id = 'user-4'"
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("user-4", cursor.getString(0))
            assertEquals("Student", cursor.getString(1))
            assertEquals("bio", cursor.getString(2))
            assertEquals("Example College", cursor.getString(3))
            assertEquals("B.Tech", cursor.getString(4))
            assertEquals("resume.pdf", cursor.getString(5))
            assertEquals("content://resume/1", cursor.getString(6))
            assertEquals(1_767_225_600_000L, cursor.getLong(7))
        }
        migrated.query("SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = 'sync_outbox'").use {
            assertTrue(it.moveToFirst())
            assertEquals(0, it.getInt(0))
        }
        migrated.query("SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = 'pending_change'").use {
            assertTrue(it.moveToFirst())
            assertEquals(1, it.getInt(0))
        }
        migrated.query("PRAGMA table_info(profiles)").use { cursor ->
            val columns = mutableSetOf<String>()
            while (cursor.moveToNext()) columns += cursor.getString(1)
            assertTrue("etag" in columns)
            assertTrue("lastPulledAt" in columns)
            assertTrue("resumeUri" in columns)
            assertTrue("serverVersion" !in columns)
            assertTrue("localRevision" !in columns)
            assertTrue("syncStatus" !in columns)
            assertTrue("resumeUploadedDate" !in columns)
            assertTrue("isResumeVerified" !in columns)
        }
        migrated.close()
    }

    @Test
    fun migrationQuarantinesFallbackIdWithoutDroppingCollidingLegacyRows() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "profile-migration-legacy-id"
        context.deleteDatabase(databaseName)
        val openHelper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(databaseName)
                .callback(
                    object : SupportSQLiteOpenHelper.Callback(2) {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            db.execSQL("CREATE TABLE profiles (id TEXT NOT NULL PRIMARY KEY)")
                            db.execSQL("INSERT INTO profiles (id) VALUES ('1'), ('legacy:1')")
                        }

                        override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                    }
                )
                .build()
        )
        val database = openHelper.writableDatabase

        AppDatabase.MIGRATION_2_3.migrate(database)

        database.query("SELECT id FROM profiles ORDER BY id").use { cursor ->
            val ids = mutableListOf<String>()
            while (cursor.moveToNext()) ids += cursor.getString(0)
            assertEquals(listOf("legacy:1", "legacy:1:1"), ids)
        }
        openHelper.close()
        context.deleteDatabase(databaseName)
    }
}