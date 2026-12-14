package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.repository.RouteRepo
import javax.inject.Inject

/**
 * Сценарий использования (UseCase) для генерации оптимального маршрута.
 * Выполняет серию попыток построения трека и выбирает вариант с минимальной
 * среднеквадратичной ошибкой (MSE) относительно целевой дистанции или времени.
 *
 * @property routeRepo Репозиторий построения маршрутов.
 */
class CreateRoute @Inject constructor(
    private val routeRepo: RouteRepo
) {
    suspend operator fun invoke(
        type: Int,
        distance: Int?,
        time: Int?,
        pins: List<RoutePoint>?,
        pathType: String = "Круг",

        customStart: RoutePoint? = null
    ): Result<RouteModel> {
        val attempts = when {
            type == 3 -> 2
            else -> 5
        }

        var bestLoss = Long.MAX_VALUE
        var bestRoute: RouteModel? = null
        var lastError: Throwable? = null

        repeat(attempts) {
            val routeResult = routeRepo.generateRoute(type, distance, time, pins, pathType, customStart)

            routeResult.onFailure { error ->
                lastError = error
                return@repeat
            }

            val newRoute = routeResult.getOrNull() ?: return@repeat
            if (newRoute.path.isNullOrEmpty()) return@repeat

            var currentLoss = Long.MAX_VALUE
            if (distance != null && distance > 0) {
                currentLoss = minOf(currentLoss, mse(distance, newRoute.distanceMeters))
            }
            if (time != null && time > 0) {
                currentLoss = minOf(currentLoss, mse(time * 60, newRoute.durationSeconds))
            }

            if ((distance == null || distance <= 0) && (time == null || time <= 0)) {
                return Result.success(newRoute)
            }

            if (currentLoss < bestLoss) {
                bestLoss = currentLoss
                bestRoute = newRoute
            }
        }

        val routeToSave = bestRoute
            ?: return Result.failure(lastError ?: Exception("Не удалось сгенерировать подходящий маршрут"))

        return Result.success(routeToSave)
    }

    private fun mse(yActual: Int, yPred: Int): Long {
        val diff = (yActual - yPred).toLong()
        return diff * diff
    }
}
