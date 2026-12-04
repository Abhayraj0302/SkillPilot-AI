package com.example.android.feature.settings.domain.usecase

import com.example.android.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject

class ExportDataUseCase @Inject constructor(
    private val repository: SettingsRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
