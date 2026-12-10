package com.example.android.core.sync

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.android.core.database.AppDatabase
import com.example.android.feature.profile.data.local.PendingChangeEntity
import com.example.android.feature.profile.data.local.PendingChangeEntityType
import com.example.android.feature.profile.data.local.ProfileEntity
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PendingChangePersistenceTest {
    @Test
    fun accountScopedFieldChangesSurviveDatabaseReopen() = runTest {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "pending-change-persistence.db"
        context.deleteDatabase(databaseName)
        val firstDatabase = createDatabase(context, databaseName)
        val profile = ProfileEntity(
            id = "account-a",
            fullName = "Student",
            email = "student@example.com",
            college = "Offline University",
            resumeFileName = "resume.pdf",
            resumeUri = "content://resume/1"
        )
        val changes = listOf(
            PendingChangeEntity(
                accountId = "account-a",
                entityType = PendingChangeEntityType.PROFILE,
                entityId = "account-a",
                field = "college",
                valueJson = "\"Offline University\"",
                changeId = "college-change",
                updatedAt = 1L
            ),
            PendingChangeEntity(
                accountId = "account-b",
                entityType = PendingChangeEntityType.PROFILE,
                entityId = "account-b",
                field = "skill:Kotlin",
                valueJson = "\"add\"",
                changeId = "skill-change",
                updatedAt = 2L
            )
        )
        firstDatabase.profileDao().insertProfile(profile)
        val pendingChangeDao = firstDatabase.pendingChangeDao()
        for (change in changes) pendingChangeDao.upsert(change)
        firstDatabase.close()

        val reopenedDatabase = createDatabase(context, databaseName)
        try {
            assertEquals(profile, reopenedDatabase.profileDao().getProfileEntity("account-a"))
            assertEquals(
                changes.first(),
                reopenedDatabase.pendingChangeDao()
                    .getForEntity("account-a", PendingChangeEntityType.PROFILE, "account-a")
                    .single()
            )
            val restoredOtherAccount = reopenedDatabase.pendingChangeDao()
                .getForEntity("account-b", PendingChangeEntityType.PROFILE, "account-b")
                .single()
            assertEquals(changes.last(), restoredOtherAccount)
            assertNotNull(restoredOtherAccount.valueJson)
            assertEquals("\"Offline University\"", changes.first().valueJson)
        } finally {
            reopenedDatabase.close()
            context.deleteDatabase(databaseName)
        }
    }

    private fun createDatabase(context: Context, databaseName: String): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, databaseName)
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_4_5,
                AppDatabase.MIGRATION_5_6
            )
            .build()
}