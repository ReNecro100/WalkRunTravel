package com.example.walkruntravelapp.data.source.api.airesponse

import com.example.walkruntravelapp.data.source.api.airesponse.entitites.AIResponseModelRemote
import com.example.walkruntravelapp.data.source.api.airesponse.entitites.ChatRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AIResponseAPI {
    @POST("generate-response")
    suspend fun getRecommendation(
        @Body request: ChatRequestDto
    ): Response<AIResponseModelRemote>
}