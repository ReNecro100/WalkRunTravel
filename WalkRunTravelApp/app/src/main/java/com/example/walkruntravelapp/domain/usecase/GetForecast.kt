package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.ForecastModel
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.repository.ForecastRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo
import java.time.LocalDateTime
import javax.inject.Inject

/**
 * Сценарий использования для получения прогноза погоды на указанное время и координаты.
 */
class GetForecast @Inject constructor(
    private val forecastRepo: ForecastRepo
) {
    // Просто пробрасываем Result из репозитория наверх, во ViewModel
    suspend operator fun invoke(
        time: LocalDateTime,
        lat: Double? = null,
        lon: Double? = null
    ): Result<ForecastModel> = forecastRepo.getGeneralForecast(time, lat, lon)
}