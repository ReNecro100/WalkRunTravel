package com.example.walkruntravelapp.domain

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.usecase.CreateRoute
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.util.Date

class CreateRouteTest {
    val routes = listOf(
        RouteModel(Date(), 0, 0, 100, emptyList(), "circle"),
        RouteModel(Date(), 0, 0, 450, emptyList(), "circle"),
        RouteModel(Date(), 0, 0, 495, emptyList(), "circle")
    )
    @Test
    fun `selects route with minimal distance error`() = runBlocking {
        val fakeRepo = FakeRouteRepo(routes)
        val useCase = CreateRoute(fakeRepo)

        val result = useCase(type = 1, distance = 500, time = null, pins = null)

        assertEquals(495, result?.distance_meters)
    }

    @Test
    fun `returns error when distance and time are null`() = runBlocking {
        val useCase = CreateRoute(FakeRouteRepo(routes))
        val result = useCase(type = 1, distance = null, time = null, pins = null)

        assertEquals(0,result.movementType)
    }
}