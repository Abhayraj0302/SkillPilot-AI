package com.example.android.feature.settings.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AccountDeletionResponseDto(
    val deleted: Boolean
)