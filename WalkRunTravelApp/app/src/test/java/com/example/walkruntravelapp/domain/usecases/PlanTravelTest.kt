package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeAIResponseRepo
import com.example.walkruntravelapp.domain.FakeRouteRepo
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.usecase.PlanTravel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class PlanTravelTest {

    @Test
    fun `returns failure when route path is empty`() = runTest {
        val emptyRoute = RouteModel(Date(), 3, 0, 495, emptyList(), "Линия")
        val useCase = PlanTravel(FakeAIResponseRepo(), FakeRouteRepo())

        val result = useCase(emptyRoute)

        assertTrue(result.isFailure)
    }

    @Test
    fun `returns AI travel guide containing resolved city name`() = runTest {
        val route = RouteModel(
            Date(), 3, 3600, 52_000,
            listOf(
                RoutePoint(56.32, 44.00),
                RoutePoint(56.04, 45.08)
            ),
            pathType = "Линия"
        )
        val fakeRouteRepo = FakeRouteRepo().apply { fakePlaceName = "Лысково" }
        val useCase = PlanTravel(FakeAIResponseRepo(), fakeRouteRepo)

        val result = useCase(route)

        assertTrue(result.isSuccess)
        val reply = result.getOrNull()
        assertTrue(reply!!.contains("Лысково"))
    }
}
