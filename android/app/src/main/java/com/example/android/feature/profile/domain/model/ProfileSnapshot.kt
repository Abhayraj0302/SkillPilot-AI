package com.example.android.feature.profile.domain.model

data class ProfileSnapshot(
    val profile: StudentProfile,
    val freshness: CacheFreshness,
    val lastPulledAt: Long?,
    val syncStatus: ProfileSyncStatus
)

enum class CacheFreshness {
    FRESH,
    STALE
}

enum class ProfileSyncStatus {
    SYNCED,
    PENDING,
    FAILED
}