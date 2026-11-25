package com.example.walkruntravelapp.domain.model

import java.util.Date

data class RouteModel(
    var createdAt: Date,
    var movementType: Int,
    var durationSeconds: Int,
    var distanceMeters: Int,
    var path: List<RoutePoint>?,
    var pathType: String
)

data class RoutePoint(
    var lat: Double, var lon: Double,
    var name: String?=null,
    var duration: Int?=null,
){
    override fun toString() = "${lat} ${lon}"
}
