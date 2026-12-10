package com.example.android.feature.profile.presentation.academicdetails

import com.example.android.feature.profile.domain.model.CacheFreshness
import com.example.android.feature.profile.domain.model.ProfilePatch
import com.example.android.feature.profile.domain.model.ProfileSnapshot
import com.example.android.feature.profile.domain.model.ProfileSyncStatus
import com.example.android.feature.profile.domain.model.StudentProfile
import com.example.android.feature.profile.domain.repository.ProfileRepository
import com.example.android.feature.profile.domain.repository.ProfileSaveResult
import com.example.android.feature.profile.domain.usecase.GetProfileUseCase
import com.example.android.feature.profile.domain.usecase.UpdateAcademicRecordUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AcademicDetailsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeProfileRepository(
        profile: StudentProfile,
        freshness: CacheFreshness = CacheFreshness.FRESH
    ) : ProfileRepository {
        private val profileState = MutableStateFlow(profile)
        private val snapshotState = MutableStateFlow(
            ProfileSnapshot(profile, freshness, System.currentTimeMillis(), ProfileSyncStatus.SYNCED)
        )
        var refreshCount = 0
        var profileWriteCount = 0
        var savedPatch: ProfilePatch? = null
        var refreshGate: CompletableDeferred<Unit>? = null

        override suspend fun getProfile(): StudentProfile = profileState.value

        override fun observeProfile(): Flow<StudentProfile?> = profileState.map { it }

        override fun observeProfileSnapshot(): Flow<ProfileSnapshot?> = snapshotState.map { it }

        override suspend fun refreshProfile(force: Boolean) {
            refreshCount += 1
            refreshGate?.await()
        }

        override suspend fun updateProfile(patch: ProfilePatch): ProfileSaveResult {
            profileWriteCount += 1
            savedPatch = patch
            return ProfileSaveResult.SAVED
        }

        override suspend fun retryFailedProfileSync() = Unit
    }

    private lateinit var repository: FakeProfileRepository
    private lateinit var viewModel: AcademicDetailsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun unchangedNormalizedAcademicFieldsNavigateWithoutSavingOrLoading() {
        repository = FakeProfileRepository(
            StudentProfile(
                id = "user_1",
                college = " Example   College ",
                degree = "",
                branch = "Computer Science",
                semester = "semester4",
                graduationYear = ""
            )
        )
        viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        var navigatedBack = false
        viewModel.saveAcademicDetails { navigatedBack = true }

        assertTrue(navigatedBack)
        assertEquals(0, repository.profileWriteCount)
        assertEquals(0, repository.refreshCount)
        assertFalse(viewModel.uiState.value.isSaving)
        assertFalse(viewModel.uiState.value.isSuccess)
    }

    @Test
    fun changedAcademicValuesAreSavedAndThenNavigate() {
        repository = FakeProfileRepository(StudentProfile(id = "user_1"))
        viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onCollegeSelected("New University")

        var navigatedBack = false
        viewModel.saveAcademicDetails { navigatedBack = true }
        assertFalse(navigatedBack)

        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(navigatedBack)
        assertEquals(1, repository.profileWriteCount)
        assertEquals(mapOf("college" to "New University"), repository.savedPatch?.fields)
        assertFalse(viewModel.uiState.value.isSaving)
    }

    @Test
    fun staleCachedValuesStayVisibleDuringBackgroundRefresh() {
        repository = FakeProfileRepository(
            StudentProfile(id = "user_1", college = "Cached University"),
            freshness = CacheFreshness.STALE
        ).apply {
            refreshGate = CompletableDeferred()
        }
        viewModel = createViewModel()

        testDispatcher.scheduler.runCurrent()

        assertEquals("Cached University", viewModel.uiState.value.college)
        assertTrue(viewModel.uiState.value.hasCachedData)
        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isRefreshing)
        assertEquals(1, repository.refreshCount)

        repository.refreshGate?.complete(Unit)
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isRefreshing)
    }

    private fun createViewModel() = AcademicDetailsViewModel(
        getProfileUseCase = GetProfileUseCase(repository),
        updateAcademicRecordUseCase = UpdateAcademicRecordUseCase(repository)
    )
}