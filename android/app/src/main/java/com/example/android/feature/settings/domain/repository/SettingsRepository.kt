package com.example.android.feature.settings.domain.repository

interface SettingsRepository {
    suspend fun exportData()
    suspend fun deleteData()
}
