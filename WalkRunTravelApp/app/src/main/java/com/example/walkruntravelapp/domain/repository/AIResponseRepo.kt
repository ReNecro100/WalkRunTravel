package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.AIResponseModel
import kotlinx.coroutines.flow.Flow

interface AIResponseRepo {
    fun observeChatHistory(): Flow<List<Pair<String, Boolean>>>
    suspend fun getResponse(msg: String): Result<AIResponseModel>
    suspend fun clearHistory()
}