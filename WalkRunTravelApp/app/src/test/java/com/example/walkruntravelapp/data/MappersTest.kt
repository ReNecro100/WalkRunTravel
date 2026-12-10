package com.example.walkruntravelapp.data

import com.example.walkruntravelapp.data.di.toAppError
import com.yandex.mapkit.geometry.Point
import com.example.walkruntravelapp.data.source.maps.entities.MapRouteResult
import com.example.walkruntravelapp.data.source.maps.entities.toDomain
import com.example.walkruntravelapp.domain.model.AppError
import com.example.walkruntravelapp.domain.model.RoutePoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class MappersTest {

    @Test
    fun `toAppError maps network and timeout exceptions to human-readable AppError`() {
        assertTrue(UnknownHostException("Unable to resolve host").toAppError() is AppError.NoInternet)
        assertTrue(SocketTimeoutException("timeout").toAppError() is AppError.Timeout)
        assertTrue(IllegalStateException("Invalid login credentials").toAppError() is AppError.Unauthorized)
    }

    @Test
    fun `MapRouteResult toDomain preserves polyline order and attaches pin metadata`() {
        val rawResult = MapRouteResult(
            distanceMeters = 1200,
            durationSeconds = 900,
            points = listOf(
                Point(56.320, 44.000),
                Point(56.325, 44.005),
                Point(56.330, 44.010)
            )
        )
        val pins = listOf(RoutePoint(56.3251, 44.0051, name = "Парк", duration = 15))

        val domainModel = rawResult.toDomain(movementType = 1, pathType = "Линия", customPins = pins)

        assertEquals(3, domainModel.path?.size)
        assertEquals("Парк", domainModel.path?.get(1)?.name)
        assertEquals(900 + 15 * 60, domainModel.durationSeconds)
    }
}
