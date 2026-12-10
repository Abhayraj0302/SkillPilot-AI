package com.example.android.feature.profile.domain.usecase

import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.domain.model.ProfileSnapshot
import com.example.android.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(): StudentProfile {
        return repository.getProfile()
    }

    fun observeProfile(): Flow<StudentProfile?> = repository.observeProfile()

    fun observeProfileSnapshot(): Flow<ProfileSnapshot?> = repository.observeProfileSnapshot()

    suspend fun refreshProfile(force: Boolean = false) = repository.refreshProfile(force)

    suspend fun retryFailedProfileSync() = repository.retryFailedProfileSync()
}
