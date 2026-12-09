package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeRouteRepo
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.usecase.route.GetUserRouteStatsUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class GetUserRouteStatsUseCaseTest {

    @Test
    fun `returns accurate counts for walks runs and travels`() = runTest {
        val fakeRepo = FakeRouteRepo().apply {
            savedRoutes.addAll(
                listOf(
                    RouteModel(Date(), 1, 600, 1000, emptyList(), "Круг"),
                    RouteModel(Date(), 1, 900, 1500, emptyList(), "Линия"),
                    RouteModel(Date(), 2, 1200, 3000, emptyList(), "Круг"),
                    RouteModel(Date(), 3, 3600, 50000, emptyList(), "Линия")
                )
            )
        }
        val useCase = GetUserRouteStatsUseCase(fakeRepo)

        val result = useCase()

        assertTrue(result.isSuccess)
        assertEquals(Triple(2, 1, 1), result.getOrNull())
    }

    @Test
    fun `returns failure when stats query fails`() = runTest {
        val fakeRepo = FakeRouteRepo().apply { shouldFail = true }
        val useCase = GetUserRouteStatsUseCase(fakeRepo)

        val result = useCase()

        assertTrue(result.isFailure)
    }
}
