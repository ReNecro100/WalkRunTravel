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
    // 1. Суммируем время пребывания во всех метках (переводим минуты в секунды)
    val pinsStaySeconds = customPins?.sumOf { (it.duration ?: 0) * 60 } ?: 0

    // 2. Сохраняем пользовательские метки с их названиями и длительностью,
    //    а следом добавляем все точки построенной геолинии маршрута
    val combinedPath = buildList {
        if (!customPins.isNullOrEmpty()) {
            addAll(customPins)
        }
        addAll(points.map { it.toDomainPoint() })
    }

    return RouteModel(
        createdAt = Date(),
        movementType = movementType,
        durationSeconds = durationSeconds + pinsStaySeconds,
        distanceMeters = distanceMeters,
        path = combinedPath,
        pathType = pathType
    )
}
