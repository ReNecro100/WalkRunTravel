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

class FakeRouteRepo (
    private val routesToReturn: List<RouteModel>
) : RouteRepo {
    private var callCount = 0
    override suspend fun generateRoute(
        type: Int,
        distance: Int?,
        time: Int?,
        pins: List<RoutePoint>?
    ): RouteModel {
        val route = routesToReturn[callCount % routesToReturn.size]
        callCount++
        return route
    }

    override suspend fun saveRoute(route: RouteModel) {
        TODO("Not yet implemented")
    }
}

class FakeAIResponseRepo() : AIResponseRepo {
    override suspend fun getResponse(msg: String): AIResponseModel {
        return AIResponseModel(msg)
    }
}

class FakeForecastRepo() : ForecastRepo {
    override suspend fun getGeneralForecast(time: LocalDateTime): ForecastModel {
        return ForecastModel(
            "Nizhny Novgorod",
            time,
            condition = "sunny",
            temperature = 14.0,
            humidity = 65.0,
            windSpeed = 1.3,
            windDirection = "NW",
            hourlyForecast = listOf(
                HourlyForecast(
                    time.plusHours(1),
                    temperature = 14.5,
                    condition = "cloudy"
                    ),
                HourlyForecast(
                    time.plusHours(2),
                    temperature = 14.3,
                    condition = "cloudy"
                ),
                HourlyForecast(
                    time.plusHours(3),
                    temperature = 15.0,
                    condition = "cloudy"
                )
            )
        )
    }

}

class FakeUserDataRepo() : UserDataRepo{
    override suspend fun logIn(
        login: String,
        password: String
    ): UserDataModel {
        return UserDataModel(
            uuid = UUID(3, 6),
            login = login,
            name = "Andrzej",
            surname = "Olszewski",
            yandexId = null,
            email = "andrzejolszewski@yandex.ru", //Капец, это ж реально почти моя почта от яндекса
            doesRunningPlan = true,
            RunningProgress = 2,
            createdAt = Date(2007, 10, 30)
        )
    }

    override suspend fun signIn(user: UserDataRepo) {
        TODO("Not yet implemented")
    }

}