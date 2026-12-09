package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeUserDataRepo
import com.example.walkruntravelapp.domain.usecase.auth.LogInUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogInUseCaseTest {

    @Test
    fun `returns user on valid credentials`() = runTest {
        val fakeRepo = FakeUserDataRepo()
        val useCase = LogInUseCase(fakeRepo)

        val result = useCase("andrzej", "123456")

        assertTrue(result.isSuccess)
        assertEquals("andrzej", result.getOrNull()?.login)
    }

    @Test
    fun `returns failure when repository fails`() = runTest {
        val fakeRepo = FakeUserDataRepo().apply { shouldFail = true }
        val useCase = LogInUseCase(fakeRepo)

        val result = useCase("andrzej", "wrong")

        assertTrue(result.isFailure)
    }
}
