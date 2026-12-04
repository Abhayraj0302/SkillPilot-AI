package com.example.android.feature.assistant.data.repository

import com.example.android.feature.assistant.data.local.MessageDao
import com.example.android.feature.assistant.data.remote.AssistantApi
import com.example.android.feature.assistant.domain.model.ChatMessage
import com.example.android.feature.assistant.domain.repository.AssistantRepository
import javax.inject.Inject

class AssistantRepositoryImpl @Inject constructor(
    private val api: AssistantApi,
    private val dao: MessageDao
) : AssistantRepository {
    override suspend fun sendMessage(message: String): ChatMessage = ChatMessage()
    override suspend fun getChatHistory(): List<ChatMessage> = emptyList()
}
