package com.example.walkruntravelapp.domain.usecase
import androidx.compose.ui.graphics.vector.EmptyPath
import com.example.walkruntravelapp.domain.model.AIResponseModel
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo;
import javax.inject.Inject

class PlanTravel @Inject constructor(
    private val aiResponseRepo: AIResponseRepo
) {
    suspend operator fun invoke(travelRoute: RouteModel): Result<String> {
        // 1. Валидация на уровне домена
        if (travelRoute.path.isNullOrEmpty()) {
            return Result.failure(IllegalArgumentException("Ошибка: маршрут не содержит точек (path is empty)"))
        }

        var lastPoint = (travelRoute.path as List<Any?>).last()
        val prompt = "Расскажи, что можно посмотреть в населённом пункте по координатам $lastPoint"

        // 2. Делаем запрос и с помощью map превращаем Result<AIResponseModel> в Result<String>
        return aiResponseRepo.getResponse(prompt).map { aiModel ->
            aiModel.message
        }
    }
}