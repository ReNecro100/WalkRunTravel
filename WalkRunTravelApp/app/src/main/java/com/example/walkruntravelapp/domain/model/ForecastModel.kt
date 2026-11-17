package com.example.walkruntravelapp.domain.model

import java.util.Date

data class ForecastModel(
    var city: String,
    var time: Date,
    var condition: String,
    var temperature: Float,
    var humidity: Float,
    var windSpeed: Float,
    val hourlyForecast: List<HourlyForecast>
)

data class HourlyForecast(
    val time: Date, // "15:00"
    val temp: Double,
    val condition: String
)