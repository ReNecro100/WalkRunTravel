package com.example.walkruntravelapp.domain

import com.example.walkruntravelapp.domain.model.AIResponseModel
import com.example.walkruntravelapp.domain.model.ForecastModel
import com.example.walkruntravelapp.domain.model.HourlyForecast
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.repository.ForecastRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Date
import java.util.UUID

// ==========================================================
// FAKE ROUTE REPO
// ==========================================================
class FakeRouteRepo(
    private val routesToReturn: List<RouteModel>
) : RouteRepo {
    private var callCount = 0

    // Добавляем возможность симулировать ошибку сети/БД для тестов
    var shouldFail: Boolean = false

    override suspend fun generateRoute(
        type: Int,
        distance: Int?,
        time: Int?,
        pins: List<RoutePoint>?
    ): Result<RouteModel> {
        if (shouldFail) {
            return Result.failure(Exception("Fake network error in generateRoute"))
        }

        val route = routesToReturn[callCount % routesToReturn.size]
        callCount++
        return Result.success(route)
    }

    override suspend fun saveRoute(route: RouteModel) {
        TODO()
    }
}

// ==========================================================
// FAKE AI RESPONSE REPO
// ==========================================================
class FakeAIResponseRepo : AIResponseRepo {
    var shouldFail: Boolean = false

    override suspend fun getResponse(msg: String): Result<AIResponseModel> {
        if (shouldFail) {
            return Result.failure(Exception("Fake GigaChat API error"))
        }
        // Возвращаем осмысленный фейковый ответ
        return Result.success(AIResponseModel(message = "Фейковый ИИ-ответ на запрос: $msg"))
    }
}

// ==========================================================
// FAKE FORECAST REPO
// ==========================================================
class FakeForecastRepo : ForecastRepo {
    var shouldFail: Boolean = false

    override suspend fun getGeneralForecast(time: LocalDateTime): Result<ForecastModel> {
        if (shouldFail) {
            return Result.failure(Exception("Fake Weather API error"))
        }

        val model = ForecastModel(
            city = "Nizhny Novgorod",
            time = time,
            condition = "sunny",
            temperature = 14.0,
            humidity = 65.0,
            windSpeed = 1.3,
            hourlyForecast = listOf(
                HourlyForecast(time.plusHours(1), 14.5, "cloudy"),
                HourlyForecast(time.plusHours(2), 14.3, "cloudy"),
                HourlyForecast(time.plusHours(3), 15.0, "cloudy")
            )
        )
        return Result.success(model)
    }
}

// ==========================================================
// FAKE USER DATA REPO
// ==========================================================
class FakeUserDataRepo : UserDataRepo {
    var shouldFail: Boolean = false

    override suspend fun logIn(login: String, password: String): Result<UserDataModel> {
        if (shouldFail) {
            return Result.failure(Exception("Fake Auth error: Invalid credentials"))
        }

        val model = UserDataModel(
            uuid = UUID.randomUUID(), // Лучше использовать случайный UUID для тестов
            login = login,
            name = "Andrzej",
            surname = "Olszewski",
            yandexId = null,
            email = "test@example.com", // <-- ЗАМЕНИЛ НА БЕЗОПАСНЫЙ EMAIL!
            doesRunningPlan = true,
            runningProgress = 2, // camelCase вместо PascalCase, если так в модели
            createdAt = Date() // Лучше текущую дату или фиксированную, но Date(2007, 10, 30) устарел (deprecated)
        )
        return Result.success(model)
    }

    // В оригинале было signIn(user: UserDataRepo) - это явная опечатка,
    // скорее всего там должен быть UserDataModel или просто Unit
    override suspend fun signIn(user: UserDataModel, password: String): Result<UserDataModel> {
       TODO()
    }
}