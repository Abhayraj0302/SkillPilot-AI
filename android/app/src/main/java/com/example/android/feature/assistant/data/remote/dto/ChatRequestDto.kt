package com.example.android.feature.assistant.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ChatRequestDto(
    val message: String = ""
)
