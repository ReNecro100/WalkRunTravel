package com.example.walkruntravelapp.domain

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.usecase.CreateRoute
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.util.Date

class CreateRouteTest {

    @Test
    fun `selects route with minimal distance error`() = runBlocking {
        val routes = listOf(
            RouteModel(Date(), 0, 100, 0, emptyList()),
            RouteModel(Date(), 0, 450, 0, emptyList()),
            RouteModel(Date(), 0, 500, 0, emptyList())
        )
        val fakeRepo = FakeRouteRepo(routes)
        val useCase = CreateRoute(fakeRepo)

        val result = useCase(type = 1, distance = 500, time = null)

        assertEquals(500, result?.distance_meters)
    }

    @Test
    fun `returns error when distance and time are null`() = runBlocking {
        val useCase = CreateRoute(FakeRouteRepo(emptyList()))
        val result = useCase(type = 1, distance = null, time = null)
    }
}