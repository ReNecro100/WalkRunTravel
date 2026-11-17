package com.example.walkruntravelapp

import com.example.walkruntravelapp.domain.FakeForecastRepo
import com.example.walkruntravelapp.domain.FakeUserDataRepo
import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.usecase.GetForecast
import com.example.walkruntravelapp.domain.usecase.SubscribeToRunningPlan
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Date
import java.util.UUID

class SubscribeToRunningPlanTest {
    @Test
    fun `Меняет false на true`() = runBlocking {
        var fakeRepo = FakeUserDataRepo()
        var usecase = SubscribeToRunningPlan()

        var result = usecase(UserDataModel(
            uuid = UUID(3, 6),
            login = "ReNecro100",
            name = "Andrzej",
            surname = "Olszewski",
            yandexId = null,
            email = "andrzejolszewski@yandex.ru", //Капец, это ж реально почти моя почта от яндекса
            doesRunningPlan = false,
            RunningProgress = 0,
            createdAt = Date(2007, 10, 30)
        ))
        assertEquals("andrzejolszewski@yandex.ru", result.email)
        assertEquals(true, result.doesRunningPlan)
    }
    @Test
    fun `Меняет true на false`() = runBlocking {
        var fakeRepo = FakeUserDataRepo()
        var usecase = SubscribeToRunningPlan()

        var result = usecase(UserDataModel(
            uuid = UUID(3, 6),
            login = "ReNecro100",
            name = "Andrzej",
            surname = "Olszewski",
            yandexId = null,
            email = "andrzejolszewski@yandex.ru", //Капец, это ж реально почти моя почта от яндекса
            doesRunningPlan = true,
            RunningProgress = 0,
            createdAt = Date(2007, 10, 30)
        ))
        assertEquals("andrzejolszewski@yandex.ru", result.email)
        assertEquals(false, result.doesRunningPlan)
    }
}