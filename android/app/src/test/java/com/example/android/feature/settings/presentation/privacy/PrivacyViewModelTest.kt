package com.example.android.feature.settings.presentation.privacy

import com.example.android.feature.settings.domain.model.AccountDeletionResult
import com.example.android.feature.settings.domain.repository.SettingsRepository
import com.example.android.feature.settings.domain.usecase.DeleteDataUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PrivacyViewModelTest {
    private class FakeSettingsRepository : SettingsRepository {
        var shouldFail = false
        var localDataPurged = true
        var deleteCalls = 0

        override suspend fun exportData() = Unit

        override suspend fun deleteAccount(): AccountDeletionResult {
            deleteCalls += 1
            if (shouldFail) throw IllegalStateException("Server unavailable")
            return AccountDeletionResult(localDataPurged)
        }
    }

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeSettingsRepository
    private lateinit var viewModel: PrivacyViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeSettingsRepository()
        viewModel = PrivacyViewModel(DeleteDataUseCase(repository))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun confirmedDeletionUpdatesStateAndReportsLocalPurgeResult() {
        viewModel.deleteAccount()
        dispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.accountDeleted)
        assertTrue(viewModel.uiState.value.localDataPurged)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun failedDeletionRemainsRetryableAndDoesNotReportSuccess() {
        repository.shouldFail = true

        viewModel.deleteAccount()
        dispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.accountDeleted)
        assertEquals("Server unavailable", viewModel.uiState.value.error)

        repository.shouldFail = false
        viewModel.deleteAccount()
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.accountDeleted)
        assertEquals(2, repository.deleteCalls)
    }

    @Test
    fun confirmedDeletionWithLocalPurgeFailureIsStillReportedAsDeleted() {
        repository.localDataPurged = false

        viewModel.deleteAccount()
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.accountDeleted)
        assertFalse(viewModel.uiState.value.localDataPurged)
    }
}