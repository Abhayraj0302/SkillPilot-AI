package com.example.android.feature.profile.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.android.core.datastore.TokenManager
import com.example.android.core.database.AppDatabase
import com.example.android.core.network.ApiException
import com.example.android.core.network.ApiResponse
import com.example.android.core.sync.SyncScheduler
import com.example.android.feature.profile.data.local.PendingChangeEntityType
import com.example.android.feature.profile.data.mapper.ProfileMapper
import com.example.android.feature.profile.data.remote.ProfileApi
import com.example.android.feature.profile.data.remote.dto.ProfileUpdateRequestDto
import com.example.android.feature.profile.data.remote.dto.StudentProfileDto
import com.example.android.feature.profile.domain.model.ProfilePatch
import com.example.android.feature.profile.domain.model.SkillMutation
import com.example.android.feature.profile.domain.repository.ProfileSaveResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Headers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Response

@RunWith(AndroidJUnit4::class)
class ProfileRepositorySyncTest {
    private class TestTokenManager : TokenManager {
        private val access = MutableStateFlow<String?>("access-account-a")
        private val refresh = MutableStateFlow<String?>("refresh-account-a")
        private val account = MutableStateFlow<String?>("account-a")
        private val email = MutableStateFlow<String?>("student@example.com")
        private val fullName = MutableStateFlow<String?>("Student")

        override val cachedAccessToken: String? get() = access.value
        override val cachedUserId: String? get() = account.value
        override val accessToken: Flow<String?> get() = access
        override val refreshToken: Flow<String?> get() = refresh
        override val userId: Flow<String?> get() = account
        override val userEmail: Flow<String?> get() = email
        override val userFullName: Flow<String?> get() = fullName

        override suspend fun saveTokens(accessToken: String, refreshToken: String) {
            access.value = accessToken
            refresh.value = refreshToken
        }

        override suspend fun saveUser(id: String, email: String, fullName: String) {
            account.value = id
            this.email.value = email
            this.fullName.value = fullName
        }

        override suspend fun clearTokens() {
            access.value = null
            refresh.value = null
            account.value = null
            email.value = null
            fullName.value = null
        }

        fun switchAccount(accountId: String?) {
            account.value = accountId
            access.value = accountId?.let { "access-$it" }
        }

        fun currentAccessToken(): String? = access.value
        fun currentUserId(): String? = account.value
    }

    private class TestSyncScheduler : SyncScheduler {
        val enqueuedAccounts = mutableListOf<String>()
        val canceledAccounts = mutableListOf<String>()

        override fun enqueue(accountId: String) {
            enqueuedAccounts += accountId
        }

        override fun cancel(accountId: String) {
            canceledAccounts += accountId
        }
    }

    private class FakeProfileApi(initialProfile: StudentProfileDto) : ProfileApi {
        var remoteProfile = initialProfile
        var etag = "\"etag-1\""
        var getProfileCount = 0
        val updateRequests = mutableListOf<ProfileUpdateRequestDto>()
        var onUpdate: suspend (ProfileUpdateRequestDto) -> Response<ApiResponse<StudentProfileDto>> = {
            success(remoteProfile)
        }

        override suspend fun getProfile(
            ifNoneMatch: String?,
            expectedAccountId: String,
            authorization: String
        ): Response<ApiResponse<StudentProfileDto>> {
            getProfileCount += 1
            assertEquals("account-a", expectedAccountId)
            assertEquals("Bearer access-account-a", authorization)
            return success(remoteProfile)
        }

        override suspend fun updateProfile(
            request: ProfileUpdateRequestDto,
            expectedAccountId: String,
            authorization: String
        ): Response<ApiResponse<StudentProfileDto>> {
            assertEquals(remoteProfile.id, expectedAccountId)
            assertEquals("Bearer access-$expectedAccountId", authorization)
            updateRequests += request
            return onUpdate(request)
        }

        fun success(profile: StudentProfileDto = remoteProfile): Response<ApiResponse<StudentProfileDto>> =
            Response.success(
                ApiResponse(success = true, data = profile),
                Headers.headersOf("ETag", etag)
            )
    }

    private data class Fixture(
        val database: AppDatabase,
        val api: FakeProfileApi,
        val tokenManager: TestTokenManager,
        val scheduler: TestSyncScheduler,
        val repository: ProfileRepositoryImpl
    )

    @Test
    fun oneHundredOfflineSavesCoalesceAndUnchangedSaveDoesNotEnqueue() = runTest {
        val fixture = createFixture()
        try {
            repeat(100) { index ->
                fixture.repository.updateProfile(ProfilePatch(fields = mapOf("bio" to "bio-$index")))
            }

            val pending = fixture.database.pendingChangeDao()
                .getForEntity("account-a", PendingChangeEntityType.PROFILE, "account-a")
            assertEquals(1, pending.size)
            assertEquals("bio-99", pending.single().valueJson.removeSurrounding("\""))
            assertEquals(100, fixture.scheduler.enqueuedAccounts.size)

            val unchangedResult = fixture.repository.updateProfile(ProfilePatch(fields = mapOf("bio" to "bio-99")))
            assertEquals(ProfileSaveResult.UNCHANGED, unchangedResult)
            assertEquals(100, fixture.scheduler.enqueuedAccounts.size)
            assertEquals(1, fixture.database.pendingChangeDao().getReady("account-a").size)
        } finally {
            fixture.database.close()
        }
    }

    @Test
    fun newerEditDuringPushSurvivesOlderAcknowledgementAndIsSentNext() = runTest {
        val fixture = createFixture()
        val requestStarted = CompletableDeferred<Unit>()
        val releaseRequest = CompletableDeferred<Unit>()
        try {
            fixture.repository.updateProfile(ProfilePatch(fields = mapOf("bio" to "older")))
            val oldChangeId = fixture.database.pendingChangeDao().getReady("account-a").single().changeId
            fixture.api.onUpdate = { request ->
                val value = request.set.getValue("bio").jsonPrimitive.content
                if (fixture.api.updateRequests.size == 1) {
                    requestStarted.complete(Unit)
                    releaseRequest.await()
                }
                fixture.api.remoteProfile = fixture.api.remoteProfile.copy(bio = value)
                fixture.api.success()
            }

            val syncing = async { fixture.repository.synchronizePendingChanges("account-a") }
            requestStarted.await()
            fixture.repository.updateProfile(ProfilePatch(fields = mapOf("bio" to "newer")))
            val newChangeId = fixture.database.pendingChangeDao().getReady("account-a").single().changeId
            releaseRequest.complete(Unit)

            assertFalse(syncing.await())
            assertNotEquals(oldChangeId, newChangeId)
            assertEquals("newer", fixture.database.profileDao().getProfileEntity("account-a")?.bio)
            assertEquals(newChangeId, fixture.database.pendingChangeDao().getReady("account-a").single().changeId)

            assertFalse(fixture.repository.synchronizePendingChanges("account-a"))
            assertEquals(2, fixture.api.updateRequests.size)
            assertTrue(fixture.database.pendingChangeDao().getReady("account-a").isEmpty())
            assertEquals("newer", fixture.database.profileDao().getProfileEntity("account-a")?.bio)
        } finally {
            fixture.database.close()
        }
    }

    @Test
    fun pullPreservesPendingFieldsAndAppliesOtherServerFieldsAndSkillChanges() = runTest {
        val fixture = createFixture()
        try {
            fixture.repository.updateProfile(
                ProfilePatch(
                    fields = mapOf("bio" to "local bio"),
                    skills = mapOf("Java" to SkillMutation.REMOVE)
                )
            )
            fixture.api.remoteProfile = fixture.api.remoteProfile.copy(
                bio = "server bio",
                college = "Remote University",
                skills = listOf("Java", "Kotlin")
            )

            fixture.repository.refreshProfile(force = true)

            val profile = fixture.database.profileDao().getProfileEntity("account-a")
            assertEquals("local bio", profile?.bio)
            assertEquals("Remote University", profile?.college)
            assertEquals(listOf("Kotlin"), profile?.skills)
            assertTrue(profile?.lastPulledAt != null)
        } finally {
            fixture.database.close()
        }
    }

    @Test
    fun validationErrorMarksOnlyBadFieldAndContinuesPushingOtherFields() = runTest {
        val fixture = createFixture()
        try {
            fixture.repository.updateProfile(
                ProfilePatch(fields = linkedMapOf("bio" to "too long", "phone" to "555-0100"))
            )
            fixture.api.onUpdate = { request ->
                if ("bio" in request.set) {
                    throw ApiException(
                        code = "VALIDATION_ERROR",
                        message = "Request validation failed",
                        httpStatus = 422,
                        fieldErrors = mapOf("set.bio" to "Bio exceeds maximum length")
                    )
                }
                fixture.api.remoteProfile = fixture.api.remoteProfile.copy(phone = "555-0100")
                fixture.api.success()
            }

            assertFalse(fixture.repository.synchronizePendingChanges("account-a"))

            val pending = fixture.database.pendingChangeDao()
                .getForEntity("account-a", PendingChangeEntityType.PROFILE, "account-a")
            assertEquals(1, pending.size)
            assertEquals("bio", pending.single().field)
            assertEquals("Bio exceeds maximum length", pending.single().error)
            assertEquals("555-0100", fixture.database.profileDao().getProfileEntity("account-a")?.phone)
            assertEquals(2, fixture.api.updateRequests.size)
        } finally {
            fixture.database.close()
        }
    }

    @Test
    fun retryableServerErrorKeepsRowsAndSessionAndLaterRetrySucceeds() = runTest {
        val fixture = createFixture()
        try {
            fixture.repository.updateProfile(ProfilePatch(fields = mapOf("bio" to "queued")))
            fixture.api.onUpdate = {
                throw ApiException("SERVER_ERROR", "Temporary failure", 500)
            }

            assertTrue(fixture.repository.synchronizePendingChanges("account-a"))
            assertEquals(1, fixture.database.pendingChangeDao().getReady("account-a").size)
            assertEquals("account-a", fixture.tokenManager.currentUserId())
            assertEquals("access-account-a", fixture.tokenManager.currentAccessToken())

            fixture.api.onUpdate = { request ->
                val value = request.set.getValue("bio").jsonPrimitive.content
                fixture.api.remoteProfile = fixture.api.remoteProfile.copy(bio = value)
                fixture.api.success()
            }
            assertFalse(fixture.repository.synchronizePendingChanges("account-a"))
            assertTrue(fixture.database.pendingChangeDao().getReady("account-a").isEmpty())
        } finally {
            fixture.database.close()
        }
    }

    @Test
    fun loggedOutOrDifferentAccountCannotPushAnotherAccountsRows() = runTest {
        val fixture = createFixture()
        try {
            fixture.repository.updateProfile(ProfilePatch(fields = mapOf("bio" to "account a value")))
            val requestCount = fixture.api.updateRequests.size

            fixture.tokenManager.switchAccount("account-b")
            assertFalse(fixture.repository.synchronizePendingChanges("account-a"))
            fixture.tokenManager.switchAccount(null)
            assertFalse(fixture.repository.synchronizePendingChanges("account-a"))

            assertEquals(requestCount, fixture.api.updateRequests.size)
            assertEquals(1, fixture.database.pendingChangeDao().getReady("account-a").size)

            fixture.tokenManager.switchAccount("account-a")
            fixture.api.onUpdate = { request ->
                val value = request.set.getValue("bio").jsonPrimitive.content
                fixture.api.remoteProfile = fixture.api.remoteProfile.copy(bio = value)
                fixture.api.success()
            }
            assertFalse(fixture.repository.synchronizePendingChanges("account-a"))
            assertTrue(fixture.database.pendingChangeDao().getReady("account-a").isEmpty())
        } finally {
            fixture.database.close()
        }
    }

    private suspend fun createFixture(): Fixture {
        val database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        val api = FakeProfileApi(initialProfile())
        val tokenManager = TestTokenManager()
        val scheduler = TestSyncScheduler()
        val mapper = ProfileMapper()
        database.profileDao().insertProfile(mapper.toEntity(mapper.toDomain(api.remoteProfile)))
        val repository = ProfileRepositoryImpl(
            api = api,
            database = database,
            profileDao = database.profileDao(),
            pendingChangeDao = database.pendingChangeDao(),
            tokenManager = tokenManager,
            mapper = mapper,
            syncScheduler = scheduler
        )
        return Fixture(database, api, tokenManager, scheduler, repository)
    }

    private fun initialProfile() = StudentProfileDto(
        id = "account-a",
        fullName = "Student",
        email = "student@example.com",
        bio = "initial bio",
        skills = listOf("Java"),
        college = "Initial University",
        updatedAt = "2026-12-09T12:00:00Z"
    )
}