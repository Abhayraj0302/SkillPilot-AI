package com.example.android.feature.profile.data.repository

import com.example.android.core.datastore.TokenManager
import com.example.android.core.network.ApiException
import com.example.android.core.network.ApiResponse
import com.example.android.feature.profile.data.local.ProfileDao
import com.example.android.feature.profile.data.local.ProfileEntity
import com.example.android.feature.profile.data.mapper.ProfileMapper
import com.example.android.feature.profile.data.remote.ProfileApi
import com.example.android.feature.profile.data.remote.dto.ProfileUpdateRequestDto
import com.example.android.feature.profile.data.remote.dto.StudentProfileDto
import com.example.android.feature.profile.domain.model.StudentProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.Response

class ProfileRepositoryImplTest {

    private class FakeProfileDao(initialProfile: ProfileEntity) : ProfileDao {
        private val profiles = mutableMapOf(initialProfile.id to initialProfile)

        override fun getProfile(id: String): Flow<ProfileEntity?> = MutableStateFlow(profiles[id])

        override suspend fun getProfileEntity(id: String): ProfileEntity? = profiles[id]

        override suspend fun insertProfile(profile: ProfileEntity) {
            profiles[profile.id] = profile
        }
    }

    private class FakeProfileApi : ProfileApi {
        var updateRequest: ProfileUpdateRequestDto? = null
        var failUpdate = false

        private val remoteProfile = StudentProfileDto(
            id = "mongo-user",
            fullName = "Student",
            email = "student@example.com"
        )

        override suspend fun getProfile(): Response<ApiResponse<StudentProfileDto>> =
            Response.success(ApiResponse(success = true, data = remoteProfile))

        override suspend fun updateProfile(
            request: ProfileUpdateRequestDto
        ): Response<ApiResponse<StudentProfileDto>> {
            updateRequest = request
            if (failUpdate) {
                val body = """{"success":false,"error":{"code":"SERVER_ERROR","message":"Could not save profile","details":null}}"""
                return Response.error(500, body.toResponseBody("application/json".toMediaType()))
            }
            return Response.success(ApiResponse(success = true, data = remoteProfile.copy(metadata = request.metadata)))
        }
    }

    private class FakeTokenManager : TokenManager {
        private val access = MutableStateFlow<String?>(null)
        private val refresh = MutableStateFlow<String?>(null)
        private val id = MutableStateFlow<String?>("mongo-user")
        private val email = MutableStateFlow<String?>("student@example.com")
        private val name = MutableStateFlow<String?>("Student")

        override val cachedAccessToken: String? = null
        override val accessToken: Flow<String?> get() = access
        override val refreshToken: Flow<String?> get() = refresh
        override val userId: Flow<String?> get() = id
        override val userEmail: Flow<String?> get() = email
        override val userFullName: Flow<String?> get() = name

        override suspend fun saveTokens(accessToken: String, refreshToken: String) {
            access.value = accessToken
            refresh.value = refreshToken
        }

        override suspend fun saveUser(id: String, email: String, fullName: String) {
            this.id.value = id
            this.email.value = email
            name.value = fullName
        }

        override suspend fun clearTokens() {
            access.value = null
            refresh.value = null
            id.value = null
            email.value = null
            name.value = null
        }
    }

    @Test
    fun getProfileUploadsLegacyLocalMetadataWhenServerMetadataIsEmpty() = runBlocking {
        val dao = FakeProfileDao(
            ProfileEntity(
                id = "1",
                fullName = "Student",
                email = "student@example.com",
                college = "Example University",
                branch = "Computer Science",
                semester = "Semester 4",
                cgpa = "8.8",
                targetRole = "ML Engineer",
                resumeFileName = "resume.pdf",
                resumeUploadedDate = "2026-12-09",
                isResumeVerified = true
            )
        )
        val api = FakeProfileApi()
        val repository = ProfileRepositoryImpl(api, dao, FakeTokenManager(), ProfileMapper())

        val profile = repository.getProfile()

        assertEquals("Example University", api.updateRequest?.metadata?.college)
        assertEquals("Computer Science", api.updateRequest?.metadata?.branch)
        assertEquals("Semester 4", api.updateRequest?.metadata?.semester)
        assertEquals("ML Engineer", api.updateRequest?.metadata?.targetRole)
        assertEquals("Example University", profile.college)
        assertEquals("mongo-user", profile.id)
        assertEquals("Example University", dao.getProfileEntity("mongo-user")?.college)
    }

    @Test
    fun updateProfileReportsRemoteFailureInsteadOfPretendingItSynced() = runBlocking {
        val dao = FakeProfileDao(ProfileEntity(id = "mongo-user"))
        val api = FakeProfileApi().apply { failUpdate = true }
        val repository = ProfileRepositoryImpl(api, dao, FakeTokenManager(), ProfileMapper())

        try {
            repository.updateProfile(StudentProfile(id = "mongo-user", college = "Example University"))
            fail("Expected a remote API failure")
        } catch (error: ApiException) {
            assertEquals(500, error.httpStatus)
            assertEquals("SERVER_ERROR", error.code)
        }
    }
}