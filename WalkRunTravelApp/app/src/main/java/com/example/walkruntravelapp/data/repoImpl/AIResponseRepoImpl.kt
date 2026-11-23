package com.example.walkruntravelapp.data.repoImpl

import com.example.walkruntravelapp.data.di.safeApiCall
import com.example.walkruntravelapp.data.source.api.airesponse.AIResponseAPI
import com.example.walkruntravelapp.data.source.api.airesponse.entitites.toData
import com.example.walkruntravelapp.data.source.api.airesponse.entitites.toDomain
import com.example.walkruntravelapp.domain.model.AIResponseModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import javax.inject.Inject

class AIResponseRepoImpl @Inject constructor(
    private val api: AIResponseAPI
) : AIResponseRepo {

    override suspend fun getResponse(msg: String): Result<AIResponseModel> {
        return safeApiCall {
            // 1. Делаем запрос, передавая DTO, созданный из строки
            api.getRecommendation(msg.toData())
        }.map { remoteModel ->
            // 2. Если запрос успешен, мапим Remote модель в Domain
            remoteModel.toDomain()
        }
    }
}