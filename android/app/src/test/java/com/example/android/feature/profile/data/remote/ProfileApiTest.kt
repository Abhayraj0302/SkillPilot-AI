package com.example.android.feature.profile.data.remote

import com.example.android.core.network.unwrapOrThrow
import com.example.android.feature.profile.data.remote.dto.ProfileMetadataDto
import com.example.android.feature.profile.data.remote.dto.ProfileUpdateRequestDto
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class ProfileApiTest {

    private val server = MockWebServer()
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private lateinit var api: ProfileApi

    @Before
    fun setUp() {
        server.start()
        api = Retrofit.Builder()
            .baseUrl(server.url("/api/v1/"))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ProfileApi::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun updateProfileUsesVersionedPatchPathAndMetadataEnvelope() = runBlocking {
        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody(
                    """{"success":true,"message":null,"data":{"id":"user-1","fullName":"Student","email":"student@example.com","metadata":{"college":"Example University","branch":null,"yearOfStudy":"Semester 4","cgpa":null,"targetRole":null,"resumeFileName":null,"resumeUploadedDate":null,"isResumeVerified":false}}}"""
                )
        )

        val response = api.updateProfile(
            ProfileUpdateRequestDto(
                metadata = ProfileMetadataDto(
                    college = "Example University",
                    branch = "Computer Science",
                    semester = "Semester 4",
                    cgpa = "8.8",
                    targetRole = "ML Engineer",
                    resumeFileName = "resume.pdf",
                    resumeUploadedDate = "2026-12-09",
                    isResumeVerified = false
                )
            )
        )

        val recordedRequest = server.takeRequest()
        assertEquals("PATCH", recordedRequest.method)
        assertEquals("/api/v1/profile", recordedRequest.path)
        val requestJson = json.parseToJsonElement(recordedRequest.body.readUtf8()).jsonObject
        assertEquals(setOf("metadata"), requestJson.keys)
        val metadata = requestJson.getValue("metadata").jsonObject
        assertEquals("Example University", metadata.getValue("college").jsonPrimitive.content)
        assertEquals("Semester 4", metadata.getValue("yearOfStudy").jsonPrimitive.content)
        assertNull(metadata["resumeUri"])

        val profile = response.unwrapOrThrow(json)
        assertEquals("user-1", profile.id)
        assertEquals("Example University", profile.metadata.college)
        assertNull(profile.metadata.branch)
    }
}