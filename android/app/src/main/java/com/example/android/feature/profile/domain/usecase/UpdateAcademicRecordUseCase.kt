package com.example.android.feature.profile.domain.usecase

import com.example.android.feature.profile.domain.model.AcademicRecord
import com.example.android.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class UpdateAcademicRecordUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(record: AcademicRecord) {
        repository.updateAcademicRecord(record)
    }
}
