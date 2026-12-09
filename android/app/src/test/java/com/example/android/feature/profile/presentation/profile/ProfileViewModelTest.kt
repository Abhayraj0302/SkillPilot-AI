package com.example.android.feature.profile.presentation.profile

import com.example.android.core.datastore.TokenManager
import com.example.android.feature.profile.domain.model.AcademicRecord
import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.domain.repository.ProfileRepository
import com.example.android.feature.profile.domain.usecase.GetProfileUseCase
import com.example.android.feature.profile.domain.usecase.UpdateProfileUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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

    private class FakeTokenManager : TokenManager {
        override val cachedAccessToken: String? = null
        override val accessToken: Flow<String?> = MutableStateFlow(null)
        override val refreshToken: Flow<String?> = MutableStateFlow(null)
        override val userId: Flow<String?> = MutableStateFlow("user_1")
        override val userEmail: Flow<String?> = MutableStateFlow("alex@example.com")
        override val userFullName: Flow<String?> = MutableStateFlow("Alex Student")

        override suspend fun saveTokens(accessToken: String, refreshToken: String) = Unit
        override suspend fun saveUser(id: String, email: String, fullName: String) = Unit
        override suspend fun clearTokens() = Unit
    }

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

        override suspend fun updateProfile(profile: StudentProfile) = Unit

        override suspend fun updateAcademicRecord(record: AcademicRecord) = Unit
    }

    private lateinit var repository: FakeProfileRepository
    private lateinit var viewModel: ProfileViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeProfileRepository()
        viewModel = ProfileViewModel(
            getProfileUseCase = GetProfileUseCase(repository),
            updateProfileUseCase = UpdateProfileUseCase(repository),
            tokenManager = FakeTokenManager()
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