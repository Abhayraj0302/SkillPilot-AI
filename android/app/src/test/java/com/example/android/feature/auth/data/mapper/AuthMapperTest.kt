package com.example.android.feature.auth.data.mapper

import com.example.android.feature.auth.data.remote.dto.TokenResponseDto
import com.example.android.feature.auth.data.remote.dto.UserDto
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthMapperTest {

    private val mapper = AuthMapper()

    @Test
    fun testUserDtoToDomain() {
        val dto = UserDto(
            id = "user_123",
            email = "user@example.com",
            fullName = "Test User",
            role = "student",
            createdAt = "2025-01-01T00:00:00Z"
        )
        val domain = mapper.toDomain(dto)

        assertEquals("user_123", domain.id)
        assertEquals("user@example.com", domain.email)
        assertEquals("Test User", domain.fullName)
        assertEquals("student", domain.role)
    }

    @Test
    fun testTokenResponseDtoToDomain() {
        val userDto = UserDto(id = "user_123", email = "user@example.com", fullName = "Test User")
        val dto = TokenResponseDto(
            accessToken = "access_xyz",
            refreshToken = "refresh_abc",
            tokenType = "bearer",
            expiresIn = 900,
            user = userDto
        )
        val domain = mapper.toDomain(dto)

        assertEquals("access_xyz", domain.accessToken)
        assertEquals("refresh_abc", domain.refreshToken)
    }
}
