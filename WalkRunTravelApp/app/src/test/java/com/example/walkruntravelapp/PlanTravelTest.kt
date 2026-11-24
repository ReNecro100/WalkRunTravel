package com.example.walkruntravelapp

import com.example.walkruntravelapp.domain.FakeAIResponseRepo
import com.example.walkruntravelapp.domain.FakeRouteRepo
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.usecase.CreateRoute
import com.example.walkruntravelapp.domain.usecase.PlanTravel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Date

class PlanTravelTest {
    @Test
    fun `не должно ломаться на пустом поле` () = runBlocking{
        var emptyRoute = RouteModel(Date(), 0, 0, 495, emptyList(), "circle")

        val fakeRepo = FakeAIResponseRepo()
        val useCase = PlanTravel(fakeRepo)

        val result = useCase(emptyRoute)

        assertEquals("Error: No path", result)
    }
    @Test
    fun `должно работать нормально в нормальных условиях` () = runBlocking{
        var notEmptyRoute = RouteModel(
            Date(), 0, 0, 495,
            listOf(
                RoutePoint(52.32, 52.00),
                RoutePoint(34.3, 22.2)
            ),
            pathType = "circle"
        )

        val fakeRepo = FakeAIResponseRepo()
        val useCase = PlanTravel(fakeRepo)

        val result = useCase(notEmptyRoute)

        assertEquals("Расскажи, что можно посмотреть в населённом пункте по координатам 34.3 22.2", result)
    }
}