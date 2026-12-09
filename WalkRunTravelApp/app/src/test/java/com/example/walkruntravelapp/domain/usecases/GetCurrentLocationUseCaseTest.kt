package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeLocationTrackerRepo
import com.example.walkruntravelapp.domain.usecase.route.GetCurrentLocationUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class GetCurrentLocationUseCaseTest {
    @Test
    fun `returns current location object`() = runBlocking {
        val locRepo = FakeLocationTrackerRepo();
        val uc = GetCurrentLocationUseCase(locRepo)

        val result = uc()

        assertEquals(result?.latitude, 56.326887)
        assertEquals(result?.longitude, 44.005986)
    }
}