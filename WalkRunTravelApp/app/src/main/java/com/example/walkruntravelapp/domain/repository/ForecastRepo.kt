package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.ForecastModel
import java.time.LocalDateTime

interface ForecastRepo {
    suspend fun getGeneralForecast(time: LocalDateTime): Result<ForecastModel>
}