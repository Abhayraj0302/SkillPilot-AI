package com.example.android.feature.profile.data.local

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "pending_change",
    primaryKeys = ["accountId", "entityType", "entityId", "field"],
    indices = [
        Index(value = ["accountId", "error", "updatedAt"]),
        Index(value = ["accountId", "entityType", "entityId", "updatedAt"])
    ]
)
data class PendingChangeEntity(
    val accountId: String,
    val entityType: String,
    val entityId: String,
    val field: String,
    val valueJson: String,
    val changeId: String,
    val updatedAt: Long,
    val error: String? = null
)

object PendingChangeEntityType {
    const val PROFILE = "PROFILE"
}