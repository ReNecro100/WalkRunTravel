package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeUserDataRepo
import com.example.walkruntravelapp.domain.usecase.auth.LogInWithYandexUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogInWithYandexUseCaseTest {

    @Test
    fun `returns user with yandexId on OAuth success`() = runTest {
        val fakeRepo = FakeUserDataRepo()
        val useCase = LogInWithYandexUseCase(fakeRepo)

        val result = useCase()

        assertTrue(result.isSuccess)
        assertEquals("987654321", result.getOrNull()?.yandexId)
    }

    @Test
    fun `returns failure when yandex OAuth fails`() = runTest {
        val fakeRepo = FakeUserDataRepo().apply { shouldFail = true }
        val useCase = LogInWithYandexUseCase(fakeRepo)

        val result = useCase()

        assertTrue(result.isFailure)
    }
}
