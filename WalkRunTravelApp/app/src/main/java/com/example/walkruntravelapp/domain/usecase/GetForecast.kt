package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.ForecastModel
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.repository.ForecastRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo
import java.util.Date
import javax.inject.Inject

class GetForecast @Inject constructor(
    private val forecastRepo: ForecastRepo,
) {
    suspend operator fun invoke(time: Date) : ForecastModel{
        return forecastRepo.getGeneralForecast()
    }
}