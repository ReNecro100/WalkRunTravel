package com.example.walkruntravelapp.domain.usecases

import app.cash.turbine.test
import com.example.walkruntravelapp.domain.FakeAIResponseRepo
import com.example.walkruntravelapp.domain.usecase.chat.ObserveChatHistoryUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveChatHistoryUseCaseTest {

    @Test
    fun `emits updated messages when chat history changes`() = runTest {
        val fakeRepo = FakeAIResponseRepo()
        val useCase = ObserveChatHistoryUseCase(fakeRepo)

        useCase().test {
            assertTrue(awaitItem().isEmpty())

            fakeRepo.getResponse("Маршрут по центру")
            val updated = awaitItem()
            assertEquals(2, updated.size)
            assertEquals("Маршрут по центру", updated[0].first)
            assertTrue(updated[0].second)
        }
    }
}
