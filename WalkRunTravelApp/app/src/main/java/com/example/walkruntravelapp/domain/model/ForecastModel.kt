package com.example.walkruntravelapp.domain.model

import java.time.LocalDateTime

data class ForecastModel(
    var city: String,
    var time: LocalDateTime,
    var condition: String,
    var temperature: Double,
    var humidity: Double,
    var windSpeed: Double,
    var windDirection: String,
    val hourlyForecast: List<HourlyForecast>
)

data class HourlyForecast(
    val time: LocalDateTime, // "15:00"
    val temperature: Double,
    val condition: String
)