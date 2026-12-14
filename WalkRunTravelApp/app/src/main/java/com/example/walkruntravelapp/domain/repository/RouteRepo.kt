package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint

/**
 * Контракт репозитория для генерации, геокодирования, сохранения маршрутов
 * и получения статистики активности пользователя.
 */
interface RouteRepo {
    suspend fun generateRoute(
        type: Int,
        distance: Int? = null,
        time: Int? = null,
        pins: List<RoutePoint>? = null,
        pathType: String = "Круг",

        customStart: RoutePoint? = null
    ): Result<RouteModel>

    suspend fun saveRoute(route: RouteModel)
    suspend fun getPlaceName(lat: Double, lon: Double): String?
    suspend fun getUserRouteStats(): Result<Triple<Int, Int, Int>>
}
