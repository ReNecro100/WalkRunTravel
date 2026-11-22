package com.example.walkruntravelapp.data.repository

import com.example.walkruntravelapp.data.di.safeApiCall
import com.example.walkruntravelapp.data.source.api.airesponse.AIResponseAPI
import com.example.walkruntravelapp.data.source.api.airesponse.entities.toChatRequestDto
import com.example.walkruntravelapp.data.source.api.airesponse.entities.toDomain
import com.example.walkruntravelapp.domain.model.AIResponseModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import javax.inject.Inject

class AIResponseRepoImpl @Inject constructor(
    private val api: AIResponseAPI
) : AIResponseRepo {

    override suspend fun getResponse(msg: String): Result<AIResponseModel> {
        return safeApiCall {
            // 1. Делаем запрос, передавая DTO, созданный из строки
            api.getRecommendation(msg.toChatRequestDto())
        }.map { remoteModel ->
            // 2. Если запрос успешен, мапим Remote модель в Domain
            remoteModel.toDomain()
        }
    }
}