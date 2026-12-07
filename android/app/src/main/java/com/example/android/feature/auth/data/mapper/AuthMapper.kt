package com.example.android.feature.auth.data.mapper

import com.example.android.feature.auth.data.remote.dto.TokenResponseDto
import com.example.android.feature.auth.data.remote.dto.UserDto
import com.example.android.feature.auth.domain.model.AuthTokens
import com.example.android.feature.auth.domain.model.User
import javax.inject.Inject

class AuthMapper @Inject constructor() {
    fun toDomain(dto: UserDto): User {
        return User(
            id = dto.id,
            email = dto.email,
            fullName = dto.fullName,
            role = dto.role
        )
    }

    fun toDomain(dto: TokenResponseDto): AuthTokens {
        return AuthTokens(
            accessToken = dto.accessToken,
            refreshToken = dto.refreshToken
        )
    }
}
