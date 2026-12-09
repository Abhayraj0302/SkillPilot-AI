package com.example.android.feature.dashboard.presentation.dashboard

import com.example.android.core.datastore.TokenManager
import com.example.android.feature.profile.domain.model.AcademicRecord
import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.domain.repository.ProfileRepository
import com.example.android.feature.profile.domain.usecase.GetProfileUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeTokenManager : TokenManager {
        val userFullNameFlow = MutableStateFlow<String?>("Rohan Kumar")
        override val cachedAccessToken: String? = null
        override val accessToken: Flow<String?> = MutableStateFlow(null)
        override val refreshToken: Flow<String?> = MutableStateFlow(null)
        override val userId: Flow<String?> = MutableStateFlow("user_1")
        override val userEmail: Flow<String?> = MutableStateFlow("rohan@example.com")
        override val userFullName: Flow<String?> = userFullNameFlow

        override suspend fun saveTokens(accessToken: String, refreshToken: String) {}
        override suspend fun saveUser(id: String, email: String, fullName: String) {
            userFullNameFlow.value = fullName
        }
        override suspend fun clearTokens() {}
    }

    private class FakeProfileRepository : ProfileRepository {
        var profile = StudentProfile(
            id = "user_1",
            fullName = "Rohan Kumar",
            email = "rohan@example.com",
            college = "IIT Bombay",
            branch = "Computer Science",
            semester = "Semester 6",
            targetRole = "Backend Engineer"
        )
        private val profileFlow = MutableStateFlow<StudentProfile?>(profile)

        override suspend fun getProfile(): StudentProfile = profile
        override fun observeProfile(): Flow<StudentProfile?> = profileFlow
        override suspend fun updateProfile(profile: StudentProfile) {
            this.profile = profile
            profileFlow.value = profile
        }
        override suspend fun updateAcademicRecord(record: AcademicRecord) {}

        fun emitProfile(profile: StudentProfile) {
            this.profile = profile
            profileFlow.value = profile
        }
    }

    private lateinit var tokenManager: FakeTokenManager
    private lateinit var profileRepository: FakeProfileRepository
    private lateinit var viewModel: DashboardViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        tokenManager = FakeTokenManager()
        profileRepository = FakeProfileRepository()
        viewModel = DashboardViewModel(
            getProfileUseCase = GetProfileUseCase(profileRepository),
            tokenManager = tokenManager
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadUserProfile_populatesGreetingNameAndMetadata() {
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.greetingPrefix)
        assertEquals("Rohan", state.userName)
        assertEquals("Semester 6", state.userDetails)
        assertEquals("Backend Engineer", state.targetRole)
    }

    @Test
    fun observesAcademicChangesFromRoomProfileFlow() {
        testDispatcher.scheduler.advanceUntilIdle()

        profileRepository.emitProfile(profileRepository.profile.copy(semester = "Semester 8"))
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Semester 8", viewModel.uiState.value.userDetails)
    }

    @Test
    fun loadUserProfile_error_setsErrorMessage() {
        val failingRepository = object : ProfileRepository {
            override suspend fun getProfile(): StudentProfile = throw RuntimeException("Network failure")
            override fun observeProfile(): Flow<StudentProfile?> = emptyFlow()
            override suspend fun updateProfile(profile: StudentProfile) {}
            override suspend fun updateAcademicRecord(record: AcademicRecord) {}
        }
        val errorViewModel = DashboardViewModel(
            getProfileUseCase = GetProfileUseCase(failingRepository),
            tokenManager = tokenManager
        )

        testDispatcher.scheduler.advanceUntilIdle()

        val state = errorViewModel.uiState.value
        assertNotNull(state.errorMessage)
        assertEquals("Failed to load profile: Network failure", state.errorMessage)
    }
}
