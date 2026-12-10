package com.example.android.feature.profile.domain.usecase

import com.example.android.feature.profile.domain.model.ProfilePatch
import com.example.android.feature.profile.domain.repository.ProfileRepository
import com.example.android.feature.profile.domain.repository.ProfileSaveResult
import javax.inject.Inject

class UpdateAcademicRecordUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(patch: ProfilePatch): ProfileSaveResult = repository.updateProfile(patch)
}
