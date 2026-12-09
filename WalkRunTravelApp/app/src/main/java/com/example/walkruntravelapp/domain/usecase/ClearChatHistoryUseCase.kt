package com.example.walkruntravelapp.domain.usecase.chat

import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import javax.inject.Inject

class ClearChatHistoryUseCase @Inject constructor(private val repo: AIResponseRepo) {
    suspend operator fun invoke() = repo.clearHistory()
}
