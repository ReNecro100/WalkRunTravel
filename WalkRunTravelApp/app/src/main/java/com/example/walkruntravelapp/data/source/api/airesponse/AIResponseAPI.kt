package com.example.walkruntravelapp.data.source.api.airesponse

import com.example.walkruntravelapp.data.source.api.airesponse.entities.AIResponseModelRemote
import com.example.walkruntravelapp.data.source.api.airesponse.entities.ChatRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface GigaChatApiService {

    @POST("functions/v1/generate-response")
    suspend fun getRecommendation(
        @Body request: ChatRequestDto
    ): Response<AIResponseModelRemote>
}