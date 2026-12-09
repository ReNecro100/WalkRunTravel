package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeUserDataRepo
import com.example.walkruntravelapp.domain.usecase.auth.LogOutUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LogOutUseCaseTest {

    @Test
    fun `clears active user session on logout`() = runTest {
        val fakeRepo = FakeUserDataRepo()
        val useCase = LogOutUseCase(fakeRepo)

        val result = useCase()

        assertTrue(result.isSuccess)
        assertNull(fakeRepo.activeUser)
    }
}
