package com.example.android.feature.settings.data.repository

import com.example.android.core.datastore.TokenManager
import com.example.android.core.network.ApiResponse
import com.example.android.core.sync.ProfileAccountLifecycleController
import com.example.android.feature.settings.data.remote.SettingsApi
import com.example.android.feature.settings.data.remote.dto.AccountDeletionResponseDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class SettingsRepositoryImplTest {
    private class FakeSettingsApi : SettingsApi {
        var shouldFail = false
        var deleteCalled = false

        override suspend fun deleteAccount(): Response<ApiResponse<AccountDeletionResponseDto>> {
            deleteCalled = true
            return if (shouldFail) {
                Response.error(500, "Server error".toResponseBody("text/plain".toMediaType()))
            } else {
                Response.success(
                    ApiResponse(success = true, data = AccountDeletionResponseDto(deleted = true))
                )
            }
        }
    }

    private class FakeTokenManager : TokenManager {
        private val access = MutableStateFlow<String?>("access")
        private val refresh = MutableStateFlow<String?>("refresh")
        private val account = MutableStateFlow<String?>("account-1")
        private val email = MutableStateFlow<String?>("user@example.com")
        private val name = MutableStateFlow<String?>("User")
        var cleared = false

        override val cachedAccessToken: String? get() = access.value
        override val accessToken: Flow<String?> get() = access
        override val refreshToken: Flow<String?> get() = refresh
        override val userId: Flow<String?> get() = account
        override val userEmail: Flow<String?> get() = email
        override val userFullName: Flow<String?> get() = name

        override suspend fun saveTokens(accessToken: String, refreshToken: String) {
            access.value = accessToken
            refresh.value = refreshToken
            cleared = false
        }

        override suspend fun saveUser(id: String, email: String, fullName: String) {
            account.value = id
            this.email.value = email
            name.value = fullName
        }

        override suspend fun clearTokens() {
            access.value = null
            refresh.value = null
            account.value = null
            email.value = null
            name.value = null
            cleared = true
        }
    }

    private class FakeProfileAccountLifecycle : ProfileAccountLifecycleController {
        val purgedAccounts = mutableListOf<String>()
        var shouldFailPurge = false

        override suspend fun onApplicationStarted() = Unit
        override suspend fun onAuthenticated(accountId: String) = Unit
        override suspend fun onForegrounded() = Unit

        override suspend fun purgeAccount(accountId: String) {
            if (shouldFailPurge) throw IllegalStateException("Database unavailable")
            purgedAccounts += accountId
        }
    }

    private lateinit var api: FakeSettingsApi
    private lateinit var tokenManager: FakeTokenManager
    private lateinit var profileLifecycle: FakeProfileAccountLifecycle
    private lateinit var repository: SettingsRepositoryImpl

    @Before
    fun setUp() {
        api = FakeSettingsApi()
        tokenManager = FakeTokenManager()
        profileLifecycle = FakeProfileAccountLifecycle()
        repository = SettingsRepositoryImpl(api, tokenManager, profileLifecycle)
    }

    @Test
    fun accountDeletionPurgesOnlyAfterServerConfirmationAndClearsCredentials() = runBlocking {
        val result = repository.deleteAccount()

        assertTrue(api.deleteCalled)
        assertEquals(listOf("account-1"), profileLifecycle.purgedAccounts)
        assertTrue(tokenManager.cleared)
        assertTrue(result.localDataPurged)
    }

    @Test
    fun failedServerDeletionKeepsLocalDataAndCredentials() = runBlocking {
        api.shouldFail = true

        try {
            repository.deleteAccount()
            throw AssertionError("Expected the API failure to be surfaced")
        } catch (_: Exception) {
            assertTrue(profileLifecycle.purgedAccounts.isEmpty())
            assertFalse(tokenManager.cleared)
        }
    }

    @Test
    fun accountDeletionClearsCredentialsAndReportsFailedLocalPurge() = runBlocking {
        profileLifecycle.shouldFailPurge = true

        val result = repository.deleteAccount()

        assertFalse(result.localDataPurged)
        assertTrue(tokenManager.cleared)
    }
}