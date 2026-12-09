package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeAIResponseRepo
import com.example.walkruntravelapp.domain.usecase.chat.ClearChatHistoryUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class ClearChatHistoryTest {
    @Test
    fun `чистит пустую историю чата`() = runBlocking {
        val fakeRepo = FakeAIResponseRepo()
        val uc = ClearChatHistoryUseCase(fakeRepo)

        uc()

        assertTrue(fakeRepo.observeChatHistory().first().isEmpty())
    }
    @Test
    fun `чистит не пустую историю чата`() = runBlocking {
        val fakeRepo = FakeAIResponseRepo()
        fakeRepo.getResponse("Привет") // наполняем историю
        val uc = ClearChatHistoryUseCase(fakeRepo)

        uc()

        assertTrue(fakeRepo.observeChatHistory().first().isEmpty())
    }
}