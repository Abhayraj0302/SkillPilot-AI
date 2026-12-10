package com.example.android.feature.profile.domain.repository

import com.example.android.feature.profile.domain.model.ProfilePatch
import com.example.android.feature.profile.domain.model.ProfileSnapshot
import com.example.android.feature.profile.domain.model.StudentProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    suspend fun getProfile(): StudentProfile
    fun observeProfile(): Flow<StudentProfile?>
    fun observeProfileSnapshot(): Flow<ProfileSnapshot?>
    suspend fun refreshProfile(force: Boolean = false)
    suspend fun updateProfile(patch: ProfilePatch): ProfileSaveResult
    suspend fun synchronizePendingChanges(accountId: String): Boolean = false
    suspend fun retryFailedProfileSync()
    suspend fun deleteAccountData(accountId: String) = Unit
}

enum class ProfileSaveResult {
    UNCHANGED,
    SAVED
}
