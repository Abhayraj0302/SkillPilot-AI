package com.example.android.feature.profile.presentation.profile

import com.example.android.feature.profile.domain.model.CacheFreshness
import com.example.android.feature.profile.domain.model.ProfilePatch
import com.example.android.feature.profile.domain.model.ProfileSnapshot
import com.example.android.feature.profile.domain.model.ProfileSyncStatus
import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.domain.repository.ProfileRepository
import com.example.android.feature.profile.domain.repository.ProfileSaveResult
import com.example.android.feature.profile.domain.usecase.GetProfileUseCase
import com.example.android.feature.profile.domain.usecase.UpdateProfileUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()


    private class FakeProfileRepository : ProfileRepository {
        val profile = StudentProfile(
            id = "user_1",
            fullName = "Alex Student",
            email = "alex@example.com",
            college = "Example University"
        )
        private val profileFlow = MutableStateFlow<StudentProfile?>(profile)
        var nextProfile: CompletableDeferred<StudentProfile>? = null

        override suspend fun getProfile(): StudentProfile {
            val pendingProfile = nextProfile
            nextProfile = null
            return pendingProfile?.await() ?: profile
        }

        override fun observeProfile(): Flow<StudentProfile?> = profileFlow

        override fun observeProfileSnapshot(): Flow<ProfileSnapshot?> = profileFlow.map {
            it?.let { current -> ProfileSnapshot(current, CacheFreshness.FRESH, null, ProfileSyncStatus.SYNCED) }
        }

        override suspend fun refreshProfile(force: Boolean) = Unit

        override suspend fun updateProfile(patch: ProfilePatch): ProfileSaveResult = ProfileSaveResult.SAVED

        override suspend fun retryFailedProfileSync() = Unit
    }

    private lateinit var repository: FakeProfileRepository
    private lateinit var viewModel: ProfileViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeProfileRepository()
        viewModel = ProfileViewModel(
            getProfileUseCase = GetProfileUseCase(repository),
            updateProfileUseCase = UpdateProfileUseCase(repository)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun refresh_keepsLoadedProfileVisibleWhileRequestIsInFlight() {
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(repository.profile, viewModel.uiState.value.profile)

        val refreshedProfile = repository.profile.copy(fullName = "Alex Updated")
        val pendingProfile = CompletableDeferred<StudentProfile>()
        repository.nextProfile = pendingProfile

        viewModel.loadProfile()
        testDispatcher.scheduler.runCurrent()
        val stateDuringRefresh = viewModel.uiState.value
        pendingProfile.complete(refreshedProfile)
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(stateDuringRefresh.isLoading)
        assertEquals(repository.profile, stateDuringRefresh.profile)
        assertEquals(refreshedProfile, viewModel.uiState.value.profile)
    }
}