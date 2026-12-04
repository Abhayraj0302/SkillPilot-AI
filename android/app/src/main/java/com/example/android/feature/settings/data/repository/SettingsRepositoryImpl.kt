package com.example.android.feature.settings.data.repository

import com.example.android.feature.settings.data.remote.SettingsApi
import com.example.android.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val api: SettingsApi
) : SettingsRepository {
    override suspend fun exportData() {}
    override suspend fun deleteData() {}
}
