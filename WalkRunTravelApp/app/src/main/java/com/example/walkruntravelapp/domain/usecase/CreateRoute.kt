package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.repository.RouteRepo
import javax.inject.Inject

class CreateRoute @Inject constructor(
    private val routeRepo: RouteRepo
) {
    suspend operator fun invoke(
        type: Int,
        distance: Int?,
        time: Int?,
        pins: List<RoutePoint>?,
        pathType: String = "Круг"
    ): Result<RouteModel> {

        var bestLoss = Long.MAX_VALUE
        var bestRoute: RouteModel? = null

        repeat(5) {
            val routeResult = routeRepo.generateRoute(type, distance, time, pins, pathType)

            if (routeResult.isFailure) {
                return routeResult
            }

            val newRoute = routeResult.getOrNull() ?: return@repeat

            if (newRoute.path.isNullOrEmpty()) {
                return@repeat
            }

            var currentLoss = Long.MAX_VALUE
            if (distance != null) {
                currentLoss = minOf(currentLoss, mse(distance, newRoute.distanceMeters))
            }
            if (time != null) {
                // Переводим минуты в секунды для корректного сравнения с durationSeconds
                currentLoss = minOf(currentLoss, mse(time * 60, newRoute.durationSeconds))
            }
            // Если ни дистанция, ни время не заданы (например, только метки) — берём первый валидный маршрут
            if (distance == null && time == null && bestRoute == null) {
                bestRoute = newRoute
            }

            if (currentLoss < bestLoss) {
                bestLoss = currentLoss
                bestRoute = newRoute
            }
        }

        val routeToSave = bestRoute ?: return Result.failure(Exception("Не удалось сгенерировать подходящий маршрут"))

        return Result.success(routeToSave)
    }

    // Используем Long, чтобы при больших дистанциях (например, 5000 м) квадрат разности не переполнял Int
    private fun mse(yActual: Int, yPred: Int): Long {
        val diff = (yActual - yPred).toLong()
        return diff * diff
    }
}
