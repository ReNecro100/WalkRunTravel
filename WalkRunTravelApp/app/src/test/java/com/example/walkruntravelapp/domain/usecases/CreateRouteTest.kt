package com.example.walkruntravelapp.domain

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.usecase.CreateRoute
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.util.Date

class CreateRouteTest {
    private val samplePath = listOf(
        RoutePoint(56.32, 44.00),
        RoutePoint(56.33, 44.01)
    )
    val routes = listOf(
        RouteModel(Date(), 0, 0, 100, samplePath, "Круг"),
        RouteModel(Date(), 0, 0, 450, samplePath, "Круг"),
        RouteModel(Date(), 0, 0, 495, samplePath, "Круг")
    )
    @Test
    fun `selects route with minimal distance error`() = runBlocking {
        val fakeRepo = FakeRouteRepo(routes)
        val useCase = CreateRoute(fakeRepo)

        val result = useCase(type = 1, distance = 500, time = null, pins = null)

        // 1. Проверяем, что операция завершилась успешно
        assertTrue(result.isSuccess)

        // 2. Достаем модель и проверяем дистанцию (495 ближе всего к 500)
        assertEquals(495, result.getOrNull()?.distanceMeters)
    }

    @Test
    fun `returns error when distance and time are null`() = runBlocking {
        val useCase = CreateRoute(FakeRouteRepo(routes))
        val result = useCase(type = 1, distance = null, time = null, pins = null)

        // Проверяем, что UseCase корректно пробросил ошибку наверх
        assertTrue(result.isFailure)

        // Опционально: можно проверить текст ошибки
        assertTrue(result.exceptionOrNull()?.message?.contains("Fake network error") == true)
    }
}

