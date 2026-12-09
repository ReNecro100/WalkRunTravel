package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeAIResponseRepo
import com.example.walkruntravelapp.domain.usecase.chat.SendChatMessageUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class SendChatMessageUseCaseTest {

    @Test
    fun `returns AI reply on valid prompt`() = runTest {
        val fakeRepo = FakeAIResponseRepo()
        val useCase = SendChatMessageUseCase(fakeRepo)

        val result = useCase("Что посмотреть в Нижнем Новгороде?")

        assertTrue(result.isSuccess)
    }

    @Test
    fun `returns failure when AI service fails`() = runTest {
        val fakeRepo = FakeAIResponseRepo().apply { shouldFail = true }
        val useCase = SendChatMessageUseCase(fakeRepo)

        val result = useCase("Привет")

        assertTrue(result.isFailure)
    }
}
