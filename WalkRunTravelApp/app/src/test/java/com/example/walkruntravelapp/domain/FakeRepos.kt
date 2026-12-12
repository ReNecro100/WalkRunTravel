package com.example.walkruntravelapp.domain

import com.example.walkruntravelapp.domain.model.AIResponseModel
import com.example.walkruntravelapp.domain.model.AppError
import com.example.walkruntravelapp.domain.model.ForecastModel
import com.example.walkruntravelapp.domain.model.HourlyForecast
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.model.TheLocationModel
import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.repository.ForecastRepo
import com.example.walkruntravelapp.domain.repository.LocationTrackerRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo
import com.example.walkruntravelapp.domain.repository.SettingsRepo
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDateTime
import java.util.Date
import java.util.UUID

// ==========================================================
// FAKE ROUTE REPO
// ==========================================================
class FakeRouteRepo(
    private val routesToReturn: List<RouteModel> = emptyList()
) : RouteRepo {
    private var callCount = 0
    var shouldFail: Boolean = false
    val savedRoutes = mutableListOf<RouteModel>()
    var fakePlaceName: String? = "Лысково"

    override suspend fun generateRoute(
        type: Int,
        distance: Int?,
        time: Int?,
        pins: List<RoutePoint>?,
        pathType: String,
        customStart: RoutePoint?
    ): Result<RouteModel> {
        if (shouldFail || (distance == null && time == null && pins.isNullOrEmpty())) {
            return Result.failure(Exception("Fake network error in generateRoute"))
        }
        if (routesToReturn.isEmpty()) {
            return Result.failure(AppError.RouteNotFound)
        }

        val route = routesToReturn[callCount % routesToReturn.size]
        callCount++
        return Result.success(route)
    }

    override suspend fun saveRoute(route: RouteModel) {
        if (shouldFail) throw AppError.NoInternet
        savedRoutes.add(route)
    }

    override suspend fun getPlaceName(lat: Double, lon: Double): String? {
        return if (shouldFail) null else fakePlaceName
    }

    override suspend fun getUserRouteStats(): Result<Triple<Int, Int, Int>> {
        if (shouldFail) return Result.failure(AppError.NoInternet)
        val walks = savedRoutes.count { it.movementType == 1 }
        val runs = savedRoutes.count { it.movementType == 2 }
        val travels = savedRoutes.count { it.movementType == 3 }
        return Result.success(Triple(walks, runs, travels))
    }
}

// ==========================================================
// FAKE LOCATION TRACKER REPO
// ==========================================================
class FakeLocationTrackerRepo : LocationTrackerRepo {
    var currentLocation: TheLocationModel? = TheLocationModel(56.326887, 44.005986)

    override suspend fun getCurrentLocation(): TheLocationModel? = currentLocation
}

// ==========================================================
// FAKE AI RESPONSE REPO
// ==========================================================
class FakeAIResponseRepo : AIResponseRepo {
    var shouldFail: Boolean = false
    private val _history = MutableStateFlow<List<Pair<String, Boolean>>>(emptyList())

    override suspend fun getResponse(msg: String): Result<AIResponseModel> {
        if (shouldFail) {
            return Result.failure(AppError.Timeout)
        }
        val reply = "Фейковый ИИ-ответ на запрос: $msg"
        _history.value = _history.value + (msg to true) + (reply to false)
        return Result.success(AIResponseModel(message = reply))
    }

    override fun observeChatHistory(): Flow<List<Pair<String, Boolean>>> = _history.asStateFlow()

    override suspend fun clearHistory() {
        _history.value = emptyList()
    }
}

// ==========================================================
// FAKE FORECAST REPO
// ==========================================================
class FakeForecastRepo : ForecastRepo {
    var shouldFail: Boolean = false

    override suspend fun getGeneralForecast(
        time: LocalDateTime,
        lat: Double?,
        lon: Double?
    ): Result<ForecastModel> {
        if (shouldFail) {
            return Result.failure(AppError.NoInternet)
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
    var activeUser: UserDataModel? = UserDataModel(
        uuid = UUID.randomUUID(),
        login = "andrzej",
        name = "Andrzej",
        surname = "Olszewski",
        yandexId = null,
        email = "test@example.com",
        doesRunningPlan = true,
        runningProgress = 2,
        createdAt = Date()
    )

    override suspend fun logIn(login: String, password: String): Result<UserDataModel> {
        if (shouldFail) {
            return Result.failure(AppError.Unauthorized)
        }
        val user = (activeUser ?: createDefaultUser(login)).copy(login = login)
        activeUser = user
        return Result.success(user)
    }

    override suspend fun signIn(user: UserDataModel, password: String): Result<UserDataModel> {
        if (shouldFail) {
            return Result.failure(AppError.NoInternet)
        }
        activeUser = user
        return Result.success(user)
    }

    override suspend fun signInWithYandex(): Result<UserDataModel> {
        if (shouldFail) {
            return Result.failure(AppError.Unauthorized)
        }
        val yandexUser = (activeUser ?: createDefaultUser("yandex_user")).copy(yandexId = "987654321")
        activeUser = yandexUser
        return Result.success(yandexUser)
    }

    override suspend fun updateRunningPlanSubscription(
        userId: String,
        subscribed: Boolean
    ): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun restoreSession(): Result<UserDataModel?> {
        if (shouldFail) {
            return Result.failure(AppError.NoInternet)
        }
        return Result.success(activeUser)
    }

    override suspend fun logOut(): Result<Unit> {
        activeUser = null
        return Result.success(Unit)
    }

    override suspend fun setRunningPlanSubscribed(userId: String, subscribed: Boolean): Result<Unit> {
        if (shouldFail) return Result.failure(AppError.ServerError)
        activeUser = activeUser?.copy(doesRunningPlan = subscribed)
        return Result.success(Unit)
    }

    override suspend fun markPlanDayCompleted(userId: String, planId: Long): Result<Unit> {
        if (shouldFail) return Result.failure(AppError.ServerError)
        activeUser = activeUser?.copy(runningProgress = planId.toInt())
        return Result.success(Unit)
    }

    private fun createDefaultUser(login: String) = UserDataModel(
        uuid = UUID.randomUUID(),
        login = login,
        name = "Andrzej",
        surname = "Olszewski",
        yandexId = null,
        email = "test@example.com",
        doesRunningPlan = false,
        runningProgress = 0,
        createdAt = Date()
    )
}

// ==========================================================
// FAKE SETTINGS REPO
// ==========================================================
class FakeSettingsRepo : SettingsRepo {
    private val _notifications = MutableStateFlow(true)

    override fun observeNotificationsEnabled(): Flow<Boolean> = _notifications.asStateFlow()

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        _notifications.value = enabled
    }
}
