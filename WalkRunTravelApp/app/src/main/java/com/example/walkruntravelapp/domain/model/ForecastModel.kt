package com.example.walkruntravelapp.domain.model

import java.util.Date

data class ForecastModel(
    var city: String,
    var time: Date,
    var condition: String,
    var temperature: Float,
    var humidity: Float,
    var windSpeed: Float,
    var windDirection: String
)