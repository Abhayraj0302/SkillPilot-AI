package com.example.android.feature.settings.domain.repository

import com.example.android.feature.settings.domain.model.AccountDeletionResult

interface SettingsRepository {
    suspend fun exportData()
    suspend fun deleteAccount(): AccountDeletionResult
}
