package com.example.android.feature.profile.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingChangeDao {
    @Query(
        """SELECT * FROM pending_change
            WHERE accountId = :accountId AND entityType = :entityType AND entityId = :entityId
            ORDER BY updatedAt, field"""
    )
    suspend fun getForEntity(accountId: String, entityType: String, entityId: String): List<PendingChangeEntity>

    @Query(
        """SELECT * FROM pending_change
            WHERE accountId = :accountId AND entityType = :entityType AND entityId = :entityId
            ORDER BY updatedAt, field"""
    )
    fun observeForEntity(accountId: String, entityType: String, entityId: String): Flow<List<PendingChangeEntity>>

    @Query("SELECT * FROM pending_change WHERE accountId = :accountId AND error IS NULL ORDER BY updatedAt, field")
    suspend fun getReady(accountId: String): List<PendingChangeEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM pending_change WHERE accountId = :accountId AND error IS NULL)")
    suspend fun hasReady(accountId: String): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM pending_change WHERE accountId = :accountId)")
    suspend fun hasAny(accountId: String): Boolean

    @Query("UPDATE pending_change SET error = NULL WHERE accountId = :accountId")
    suspend fun clearErrors(accountId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(change: PendingChangeEntity)

    @Query(
        """DELETE FROM pending_change
            WHERE accountId = :accountId AND entityType = :entityType AND entityId = :entityId
                AND field = :field AND changeId = :changeId"""
    )
    suspend fun deleteIfChangeIdMatches(
        accountId: String,
        entityType: String,
        entityId: String,
        field: String,
        changeId: String
    ): Int

    @Query(
        """UPDATE pending_change SET error = :error
            WHERE accountId = :accountId AND entityType = :entityType AND entityId = :entityId
                AND field = :field AND changeId = :changeId"""
    )
    suspend fun setError(
        accountId: String,
        entityType: String,
        entityId: String,
        field: String,
        changeId: String,
        error: String
    ): Int

    @Query("DELETE FROM pending_change WHERE accountId = :accountId")
    suspend fun deleteForAccount(accountId: String)
}