package com.example.walkruntravelapp.domain.usecase.chat

import com.example.walkruntravelapp.domain.model.AIResponseModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SendChatMessageUseCase @Inject constructor(private val repo: AIResponseRepo) {
    suspend operator fun invoke(message: String): Result<AIResponseModel> =
        repo.getResponse(message)
}

class ObserveChatHistoryUseCase @Inject constructor(private val repo: AIResponseRepo) {
    operator fun invoke(): Flow<List<Pair<String, Boolean>>> =
        repo.observeChatHistory()
}

class ClearChatHistoryUseCase @Inject constructor(private val repo: AIResponseRepo) {
    suspend operator fun invoke() = repo.clearHistory()
}
