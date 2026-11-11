package com.example.walkruntravelapp.domain.model

import java.util.Date
import kotlin.time.Duration

data class RouteModel(
    var createdAt: Date,
    var movementType: String,
    var duration_seconds: Int,
    var distance_meters: Int,
    var path: List<Float>
)
