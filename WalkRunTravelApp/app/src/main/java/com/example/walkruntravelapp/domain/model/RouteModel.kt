package com.example.walkruntravelapp.domain.model

import java.util.Date

data class RouteModel(
    var createdAt: Date,
    var movementType: Int,
    var duration_seconds: Int,
    var distance_meters: Int,
    var path: List<RoutePoint>?,
    var path_type: String
)

data class RoutePoint(
    var lat: Double, var lon: Double
){
    override fun toString() = "${lat} ${lon}"
}
