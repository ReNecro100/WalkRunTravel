package com.example.walkruntravelapp.domain.usecase.chat

import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Сценарий использования для реактивного наблюдения за историей сообщений чата.
 */
class ObserveChatHistoryUseCase @Inject constructor(private val repo: AIResponseRepo) {
    operator fun invoke(): Flow<List<Pair<String, Boolean>>> =
        repo.observeChatHistory()
}