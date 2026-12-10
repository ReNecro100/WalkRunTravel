package com.example.walkruntravelapp.presentation.viewmodel

import app.cash.turbine.test
import com.example.walkruntravelapp.domain.FakeAIResponseRepo
import com.example.walkruntravelapp.domain.FakeRouteRepo
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.usecase.PlanTravel
import com.example.walkruntravelapp.domain.usecase.chat.ClearChatHistoryUseCase
import com.example.walkruntravelapp.domain.usecase.chat.ObserveChatHistoryUseCase
import com.example.walkruntravelapp.domain.usecase.chat.SendChatMessageUseCase
import com.example.walkruntravelapp.presentation.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date

class ChatViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeAiRepo: FakeAIResponseRepo
    private lateinit var fakeRouteRepo: FakeRouteRepo
    private lateinit var viewModel: ChatViewModel

    @Before
    fun setUp() {
        fakeAiRepo = FakeAIResponseRepo()
        fakeRouteRepo = FakeRouteRepo()
        viewModel = ChatViewModel(
            sendChatMessage = SendChatMessageUseCase(fakeAiRepo),
            observeChatHistory = ObserveChatHistoryUseCase(fakeAiRepo),
            clearChatHistory = ClearChatHistoryUseCase(fakeAiRepo),
            planTravel = PlanTravel(fakeAiRepo, fakeRouteRepo)
        )
    }

    @Test
    fun `sendMessage appends user message and AI response`() = runTest {
        viewModel.updateInputText("Привет, гид!")

        viewModel.uiState.test {
            awaitItem()
            viewModel.sendMessage()
            val latest = expectMostRecentItem()
            assertFalse(latest.isLoading)
            assertEquals("", latest.inputText)
            assertEquals(2, latest.messages.size)
            assertTrue(latest.messages[0].isUser)
            assertFalse(latest.messages[1].isUser)
        }
    }

    @Test
    fun `sendMessage sets errorMessage when AI fails`() = runTest {
        fakeAiRepo.shouldFail = true
        viewModel.updateInputText("Тест")

        viewModel.sendMessage()

        assertFalse(viewModel.uiState.value.isLoading)
        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `startRouteDiscussion generates travel guide once per route`() = runTest {
        val route = RouteModel(
            createdAt = Date(1700000000000L),
            movementType = 3,
            durationSeconds = 3600,
            distanceMeters = 55_000,
            path = listOf(RoutePoint(56.32, 44.00), RoutePoint(56.04, 45.08)),
            pathType = "Линия"
        )

        viewModel.startRouteDiscussion(route)
        assertEquals(2, viewModel.uiState.value.messages.size)

        // Повторный вызов для того же маршрута не должен дублировать запрос
        viewModel.startRouteDiscussion(route)
        assertEquals(2, viewModel.uiState.value.messages.size)
    }
}
