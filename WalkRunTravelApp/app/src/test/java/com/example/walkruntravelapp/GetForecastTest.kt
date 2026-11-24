package com.example.walkruntravelapp

import com.example.walkruntravelapp.domain.FakeForecastRepo
import com.example.walkruntravelapp.domain.usecase.GetForecast
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Date

class GetForecastTest {
    @Test
    fun `при нормальных вещах работает нормально`() = runBlocking {
        var fakeRepo = FakeForecastRepo()
        var usecase = GetForecast(fakeRepo)

        var result = usecase(LocalDateTime.of(LocalDate.now(), LocalTime.of(14, 30, 0)))
        assertEquals("Nizhny Novgorod", result.getOrNull()?.city)
    }

    @Test
    fun `а как тут ещё тестировать?`(){
        TODO()
    }
}