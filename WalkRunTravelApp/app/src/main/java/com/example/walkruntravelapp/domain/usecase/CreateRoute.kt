package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo
import java.util.Date
import javax.inject.Inject

class CreateRoute @Inject constructor(
    private val routeRepo: RouteRepo
) {
    suspend operator fun invoke(
        type: Int,
        distance: Int?,
        time: Int?,
        pins: List<RoutePoint>?
    ) : Result<RouteModel> {

        var bestLoss = Int.MAX_VALUE
        var bestRoute: RouteModel? = null

        repeat(5) {
            // 1. Получаем Result из репозитория
            val routeResult = routeRepo.generateRoute(type, distance, time, pins)

            // Если репозиторий вернул ошибку, прерываем цикл и возвращаем ошибку наверх
            if (routeResult.isFailure) {
                return routeResult
            }

            val newRoute = routeResult.getOrNull() ?: return@repeat

            // Используем безопасную проверку на пустой список
            if (newRoute.path.isNullOrEmpty()) {
                return@repeat
            }

            var currentLoss = Int.MAX_VALUE
            if (distance != null) {
                currentLoss = minOf(currentLoss, mse(distance, newRoute.distanceMeters))
            }
            if (time != null) {
                currentLoss = minOf(currentLoss, mse(time, newRoute.durationSeconds))
            }

            if (currentLoss < bestLoss) {
                bestLoss = currentLoss
                bestRoute = newRoute
            }
        }

        // Если ни один маршрут не сгенерировался, возвращаем ошибку
        val routeToSave = bestRoute ?: return Result.failure(Exception("Не удалось сгенерировать подходящий маршрут"))

        // 2. Сохраняем и возвращаем Result сохранения
        //return routeRepo.saveRoute(routeToSave)
        return Result.success(routeToSave)
    }

    private fun mse(yActual: Int, yPred: Int): Int = (yActual - yPred) * (yActual - yPred)
}