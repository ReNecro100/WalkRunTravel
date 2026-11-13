package com.example.walkruntravelapp.domain.model

import java.util.Date

data class RouteModel(
    var createdAt: Date,
    var movementType: String,
    var duration_seconds: Int,
    var distance_meters: Int,
    var path: List<RoutePoint>
)

data class RoutePoint(
    var lon: Float, var lat: Float
){
    override fun toString() = "${lat} ${lon}"
}
