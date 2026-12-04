package com.example.android.feature.profile.domain.usecase

import com.example.android.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class UpdateAcademicRecordUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
