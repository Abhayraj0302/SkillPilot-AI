package com.example.android.feature.assistant.domain.usecase

import com.example.android.feature.assistant.domain.repository.AssistantRepository
import javax.inject.Inject

class GetChatHistoryUseCase @Inject constructor(
    private val repository: AssistantRepository
) {
    operator fun invoke() {
        TODO("Not yet implemented")
    }
}
