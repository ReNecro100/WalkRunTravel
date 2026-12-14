package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo
import java.util.Locale
import javax.inject.Inject

/**
 * Сценарий использования для формирования туристической справки по построенному маршруту
 * с определением конечного населённого пункта и запросом рекомендаций у ИИ-гида.
 */
class PlanTravel @Inject constructor(
    private val aiResponseRepo: AIResponseRepo,
    private val routeRepo: RouteRepo
) {
    suspend operator fun invoke(travelRoute: RouteModel): Result<String> {
        val lastPoint = travelRoute.path?.lastOrNull()
            ?: return Result.failure(IllegalArgumentException("Маршрут не содержит точек"))

        val placeName = lastPoint.name?.takeIf { it.isNotBlank() }
            ?: routeRepo.getPlaceName(lastPoint.lat, lastPoint.lon)

        val distanceKm = String.format(Locale.US, "%.1f", travelRoute.distanceMeters / 1000.0)

        val destinationText = if (!placeName.isNullOrBlank()) {
            "$placeName (дистанция маршрута — $distanceKm км)"
        } else {
            "населённый пункт по координатам ${lastPoint.lat}, ${lastPoint.lon} (дистанция — $distanceKm км)"
        }

        val prompt = "Я отправляюсь в путешествие в $destinationText. " +
                "Расскажи, что интересного можно посмотреть в этом городе и его окрестностях, " +
                "какие есть реальные достопримечательности и куда стоит заехать."

        return aiResponseRepo.getResponse(prompt).map { it.message }
    }
}
