package com.example.android.feature.profile.data.remote

import com.example.android.feature.profile.data.remote.dto.ProfileSkillsPatchDto
import com.example.android.feature.profile.data.remote.dto.ProfileUpdateRequestDto
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class ProfileApiTest {
    private val server = MockWebServer()
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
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
    fun updateProfileSendsOnlyDirectFieldChangesAndSkills() = runTest {
        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "application/json")
                .setHeader("ETag", "\"profile-hash\"")
                .setBody(
                    """{"success":true,"message":null,"data":{"id":"user-1","fullName":"Student","email":"student@example.com","bio":"AI engineer","skills":["Python","Kotlin"],"updatedAt":"2026-12-09T12:00:00Z"}}"""
                )
        )

        val response = api.updateProfile(
            request = ProfileUpdateRequestDto(
                set = mapOf("bio" to JsonPrimitive("AI engineer")),
                skills = ProfileSkillsPatchDto(add = listOf("Kotlin"))
            ),
            expectedAccountId = "user-1",
            authorization = "Bearer user-1-token"
        )

        val recordedRequest = server.takeRequest()
        assertEquals("PATCH", recordedRequest.method)
        assertEquals("/api/v1/profile", recordedRequest.path)
        assertEquals("user-1", recordedRequest.getHeader("X-Expected-Account-Id"))
        assertEquals("Bearer user-1-token", recordedRequest.getHeader("Authorization"))
        assertNull(recordedRequest.getHeader("If-Match"))
        assertNull(recordedRequest.getHeader("Idempotency-Key"))
        val requestJson = json.parseToJsonElement(recordedRequest.body.readUtf8()).jsonObject
        assertEquals(setOf("set", "skills"), requestJson.keys)
        assertEquals("AI engineer", requestJson.getValue("set").jsonObject.getValue("bio").jsonPrimitive.content)
        assertFalse("metadata" in requestJson)
        assertEquals("\"profile-hash\"", response.headers()["ETag"])
        assertEquals(listOf("Python", "Kotlin"), response.body()?.data?.skills)
    }

    @Test
    fun getProfileSendsIfNoneMatchAndAcceptsNotModified() = runTest {
        server.enqueue(MockResponse().setResponseCode(304).setHeader("ETag", "\"profile-hash\""))

        val response = api.getProfile(
            ifNoneMatch = "\"profile-hash\"",
            expectedAccountId = "user-1",
            authorization = "Bearer user-1-token"
        )

        val recordedRequest = server.takeRequest()
        assertEquals("GET", recordedRequest.method)
        assertEquals("/api/v1/profile", recordedRequest.path)
        assertEquals("\"profile-hash\"", recordedRequest.getHeader("If-None-Match"))
        assertEquals(304, response.code())
    }
}