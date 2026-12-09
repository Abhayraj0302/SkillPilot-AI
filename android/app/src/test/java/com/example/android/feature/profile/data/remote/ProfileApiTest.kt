package com.example.android.feature.profile.data.remote

import com.example.android.core.network.unwrapOrThrow
import com.example.android.feature.profile.data.remote.dto.ProfileMetadataDto
import com.example.android.feature.profile.data.remote.dto.ProfileUpdateRequestDto
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonArray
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
                    """{"success":true,"message":null,"data":{"id":"user-1","fullName":"Student","email":"student@example.com","metadata":{"bio":"AI engineer","phone":"+91 9876543210","linkedinUrl":"https://linkedin.com/in/student","githubUrl":"https://github.com/student","portfolioUrl":"https://student.dev","skills":["Python","Kotlin"],"college":"Example University","branch":null,"yearOfStudy":"Semester 4","cgpa":null,"targetRole":null,"resumeFileName":null,"resumeUploadedDate":null,"isResumeVerified":false}}}"""
                )
        )

        val response = api.updateProfile(
            ProfileUpdateRequestDto(
                metadata = ProfileMetadataDto(
                    bio = "AI engineer",
                    phone = "+91 9876543210",
                    linkedinUrl = "https://linkedin.com/in/student",
                    githubUrl = "https://github.com/student",
                    portfolioUrl = "https://student.dev",
                    skills = listOf("Python", "Kotlin"),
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
        assertEquals("AI engineer", metadata.getValue("bio").jsonPrimitive.content)
        assertEquals("+91 9876543210", metadata.getValue("phone").jsonPrimitive.content)
        assertEquals("https://linkedin.com/in/student", metadata.getValue("linkedinUrl").jsonPrimitive.content)
        assertEquals("https://github.com/student", metadata.getValue("githubUrl").jsonPrimitive.content)
        assertEquals("https://student.dev", metadata.getValue("portfolioUrl").jsonPrimitive.content)
        assertEquals(listOf("Python", "Kotlin"), metadata.getValue("skills").jsonArray.map { it.jsonPrimitive.content })
        assertNull(metadata["resumeUri"])

        val profile = response.unwrapOrThrow(json)
        assertEquals("user-1", profile.id)
        assertEquals("Example University", profile.metadata.college)
        assertEquals("AI engineer", profile.metadata.bio)
        assertEquals(listOf("Python", "Kotlin"), profile.metadata.skills)
        assertNull(profile.metadata.branch)
    }
}