package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeRouteRepo
import com.example.walkruntravelapp.domain.model.AppError
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.usecase.route.SaveRouteUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Date

class SaveRouteUseCaseTest {

    @Test
    fun `saves route into repository`() = runTest {
        val fakeRepo = FakeRouteRepo()
        val useCase = SaveRouteUseCase(fakeRepo)
        val route = RouteModel(Date(), 2, 1500, 3200, emptyList(), "Круг")

        useCase(route)

        assertEquals(1, fakeRepo.savedRoutes.size)
        assertEquals(3200, fakeRepo.savedRoutes.first().distanceMeters)
    }

    @Test(expected = AppError.NoInternet::class)
    fun `throws error when saving route without network`() = runTest {
        val fakeRepo = FakeRouteRepo().apply { shouldFail = true }
        val useCase = SaveRouteUseCase(fakeRepo)

        useCase(RouteModel(Date(), 1, 600, 1000, emptyList(), "Круг"))
    }
}
