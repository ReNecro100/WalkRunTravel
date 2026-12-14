package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.ForecastModel
import java.time.LocalDateTime

/**
 * Контракт репозитория получения прогноза погоды с поддержкой offline-first кэширования.
 */
interface ForecastRepo {
    suspend fun getGeneralForecast(
        time: LocalDateTime,
        lat: Double? = null,
        lon: Double? = null
    ): Result<ForecastModel>
}