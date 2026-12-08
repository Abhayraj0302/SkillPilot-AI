package com.example.android.core.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.Response

class EnvelopeParsingTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun testSuccessResponseParsing() {
        val jsonString = """{"success":true,"message":null,"data":{"id":"123","email":"test@example.com"}}"""
        val response = Response.success(json.decodeFromString<ApiResponse<Map<String, String>>>(jsonString))
        val data = response.unwrapOrThrow(json)

        assertEquals("123", data["id"])
        assertEquals("test@example.com", data["email"])
    }

    @Test
    fun test401ErrorResponseParsing() {
        val errorJson = """{"success":false,"error":{"code":"INVALID_CREDENTIALS","message":"Invalid email or password","details":null}}"""
        val response = Response.error<ApiResponse<String>>(
            401,
            errorJson.toResponseBody("application/json".toMediaType())
        )

        try {
            response.unwrapOrThrow(json)
            fail("Expected ApiException to be thrown")
        } catch (e: ApiException) {
            assertEquals("INVALID_CREDENTIALS", e.code)
            assertEquals("Invalid email or password", e.message)
            assertEquals(401, e.httpStatus)
            assertTrue(e.fieldErrors.isEmpty())
        }
    }

    @Test
    fun test422ValidationErrorResponseParsingWithDetails() {
        val errorJson = """
            {
              "success": false,
              "error": {
                "code": "VALIDATION_ERROR",
                "message": "Validation failed",
                "details": [
                  {
                    "location": ["body", "email"],
                    "message": "value is not a valid email address",
                    "type": "value_error.email"
                  },
                  {
                    "location": ["body", "password"],
                    "message": "ensure this value has at least 8 characters",
                    "type": "value_error.any_str.min_length"
                  }
                ]
              }
            }
        """.trimIndent()

        val response = Response.error<ApiResponse<String>>(
            422,
            errorJson.toResponseBody("application/json".toMediaType())
        )

        try {
            response.unwrapOrThrow(json)
            fail("Expected ApiException to be thrown")
        } catch (e: ApiException) {
            assertEquals("VALIDATION_ERROR", e.code)
            assertEquals("Validation failed", e.message)
            assertEquals(422, e.httpStatus)
            assertEquals("value is not a valid email address", e.fieldErrors["email"])
            assertEquals("ensure this value has at least 8 characters", e.fieldErrors["password"])
        }
    }

    @Test
    fun testMalformedBodyResponseParsing() {
        val malformedBody = "<html>Internal Server Error</html>"
        val response = Response.error<ApiResponse<String>>(
            500,
            malformedBody.toResponseBody("text/html".toMediaType())
        )

        try {
            response.unwrapOrThrow(json)
            fail("Expected ApiException to be thrown")
        } catch (e: ApiException) {
            assertEquals("HTTP_500", e.code)
            assertEquals(500, e.httpStatus)
        }
    }

    @Test
    fun testNullDataThrowsApiExceptionForNonUnitType() {
        val jsonString = """{"success":true,"message":null,"data":null}"""
        val response = Response.success(json.decodeFromString<ApiResponse<String>>(jsonString))

        try {
            response.unwrapOrThrow(json)
            fail("Expected ApiException for null data on non-Unit type")
        } catch (e: ApiException) {
            assertEquals("NULL_DATA", e.code)
            assertEquals("Response data is null", e.message)
        }
    }

    @Test
    fun testUnwrapUnitOrThrowSuccessWithNullData() {
        val jsonString = """{"success":true,"message":"Done","data":null}"""
        val response = Response.success(json.decodeFromString<ApiResponse<Unit>>(jsonString))

        response.unwrapUnitOrThrow(json)
    }
}
