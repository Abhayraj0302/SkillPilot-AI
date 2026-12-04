package com.example.android.feature.assistant.domain.repository

import com.example.android.feature.assistant.domain.model.ChatMessage

interface AssistantRepository {
    suspend fun sendMessage(message: String): ChatMessage
    suspend fun getChatHistory(): List<ChatMessage>
}
