package com.example.walkruntravelapp.data.source.maps.entities

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.yandex.mapkit.geometry.Point
import java.util.Date

data class MapRouteResult(
    val points: List<Point>,
    val distanceMeters: Int,
    val durationSeconds: Int
)

fun RoutePoint.toYandexPoint(): Point = Point(lat, lon)

fun Point.toDomainPoint(): RoutePoint = RoutePoint(
    lat = latitude,
    lon = longitude,
    name = null,
    duration = null
)

fun MapRouteResult.toDomain(
    movementType: Int,
    pathType: String,
    customPins: List<RoutePoint>? = null
): RouteModel {
    val pinsStaySeconds = customPins?.sumOf { (it.duration ?: 0) * 60 } ?: 0
    val routePoints = points.map { it.toDomainPoint() }.toMutableList()

    // Привязываем имена и длительность пользовательских меток к ближайшим точкам геолинии,
    // не нарушая порядок вершин полилинии
    if (!customPins.isNullOrEmpty() && routePoints.isNotEmpty()) {
        for (pin in customPins) {
            val nearestIndex = routePoints.indices.minByOrNull { idx ->
                val dLat = routePoints[idx].lat - pin.lat
                val dLon = routePoints[idx].lon - pin.lon
                dLat * dLat + dLon * dLon
            }
            if (nearestIndex != null) {
                routePoints[nearestIndex] = routePoints[nearestIndex].copy(
                    name = pin.name,
                    duration = pin.duration
                )
            }
        }
    }

    return RouteModel(
        createdAt = Date(),
        movementType = movementType,
        durationSeconds = durationSeconds + pinsStaySeconds,
        distanceMeters = distanceMeters,
        path = routePoints,
        pathType = pathType
    )
}