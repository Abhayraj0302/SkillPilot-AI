package com.example.android.feature.profile.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.android.core.database.AppDatabase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PendingChangeDaoTest {
    @Test
    fun queueDeduplicatesByAccountEntityAndFieldAndProtectsNewerChangeId() = runTest {
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        try {
            val dao = database.pendingChangeDao()
            val original = change(accountId = "account-a", field = "bio", changeId = "old", valueJson = "\"first\"")
            val newer = original.copy(changeId = "new", valueJson = "\"second\"")
            val otherAccount = change(accountId = "account-b", field = "bio", changeId = "other")
            val skill = change(accountId = "account-a", field = "skill:Kotlin", changeId = "skill")

            dao.upsert(original)
            dao.upsert(newer)
            dao.upsert(otherAccount)
            dao.upsert(skill)

            assertEquals(listOf(newer, skill), dao.getForEntity("account-a", "PROFILE", "account-a"))
            assertEquals(listOf(otherAccount), dao.getForEntity("account-b", "PROFILE", "account-b"))
            assertEquals(0, dao.deleteIfChangeIdMatches("account-a", "PROFILE", "account-a", "bio", "old"))
            assertEquals(1, dao.deleteIfChangeIdMatches("account-a", "PROFILE", "account-a", "bio", "new"))
            assertEquals(listOf(skill), dao.getForEntity("account-a", "PROFILE", "account-a"))
        } finally {
            database.close()
        }
    }

    @Test
    fun erroredRowsAreNotReadyUntilExplicitRetry() = runTest {
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        try {
            val dao = database.pendingChangeDao()
            val row = change(accountId = "account-a", field = "bio", changeId = "change")
            dao.upsert(row)
            assertTrue(dao.hasReady("account-a"))

            assertEquals(1, dao.setError("account-a", "PROFILE", "account-a", "bio", "change", "Bio is too long"))
            assertFalse(dao.hasReady("account-a"))
            assertEquals("Bio is too long", dao.getForEntity("account-a", "PROFILE", "account-a").single().error)

            dao.clearErrors("account-a")
            assertTrue(dao.hasReady("account-a"))
        } finally {
            database.close()
        }
    }

    private fun change(
        accountId: String,
        field: String,
        changeId: String,
        valueJson: String = "\"value\""
    ) = PendingChangeEntity(
        accountId = accountId,
        entityType = "PROFILE",
        entityId = accountId,
        field = field,
        valueJson = valueJson,
        changeId = changeId,
        updatedAt = 1L
    )
}