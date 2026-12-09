package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeForecastRepo
import com.example.walkruntravelapp.domain.usecase.GetForecast
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class GetForecastTest {

    @Test
    fun `returns forecast for valid date and time`() = runTest {
        val fakeRepo = FakeForecastRepo()
        val useCase = GetForecast(fakeRepo)

        val result = useCase(LocalDateTime.of(LocalDate.now(), LocalTime.of(14, 30, 0)))

        assertTrue(result.isSuccess)
        assertEquals("Nizhny Novgorod", result.getOrNull()?.city)
    }

    @Test
    fun `returns failure when forecast repository fails`() = runTest {
        val fakeRepo = FakeForecastRepo().apply { shouldFail = true }
        val useCase = GetForecast(fakeRepo)

        val result = useCase(LocalDateTime.of(LocalDate.now(), LocalTime.of(14, 30, 0)))

        assertTrue(result.isFailure)
    }
}
