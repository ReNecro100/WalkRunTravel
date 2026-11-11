package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.ForecastModel

interface ForecastRepo {
    suspend fun getGeneralForecast(): List<ForecastModel>
}