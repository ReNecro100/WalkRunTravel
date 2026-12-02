package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo
import javax.inject.Inject

class PlanTravel @Inject constructor(
    private val aiResponseRepo: AIResponseRepo,
    private val routeRepo: RouteRepo
) {
    suspend operator fun invoke(travelRoute: RouteModel): Result<String> {
        val lastPoint = travelRoute.path?.lastOrNull()
            ?: return Result.failure(IllegalArgumentException("Ошибка: маршрут не содержит точек"))

        val placeName = lastPoint.name?.takeIf { it.isNotBlank() }
            ?: routeRepo.getPlaceName(lastPoint.lat, lastPoint.lon)

        val locationDescription = if (!placeName.isNullOrBlank()) {
            "$placeName (координаты: ${lastPoint.lat}, ${lastPoint.lon})"
        } else {
            "координатам ${lastPoint.lat}, ${lastPoint.lon}"
        }

        val prompt = "Я отправляюсь в путешествие в $locationDescription. " +
                "Расскажи, что интересного можно посмотреть в этом населённом пункте и его окрестностях, " +
                "какие есть достопримечательности и куда стоит заехать. " +
                "Пиши простым текстом без Markdown-символов (не используй ** и #)."

        return aiResponseRepo.getResponse(prompt).map { aiModel ->
            aiModel.message
        }
    }
}
