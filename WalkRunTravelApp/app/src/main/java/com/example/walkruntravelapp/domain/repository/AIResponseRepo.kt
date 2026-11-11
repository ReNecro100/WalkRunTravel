package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.AIResponseModel

interface AIResponseRepo {
    suspend fun sendResponse(responseModel: AIResponseModel)
    suspend fun getResponse(): AIResponseModel
}