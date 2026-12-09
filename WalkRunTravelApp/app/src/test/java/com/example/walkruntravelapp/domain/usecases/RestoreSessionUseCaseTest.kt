package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeUserDataRepo
import com.example.walkruntravelapp.domain.usecase.auth.RestoreSessionUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RestoreSessionUseCaseTest {

    @Test
    fun `returns active user when session exists`() = runTest {
        val fakeRepo = FakeUserDataRepo()
        val useCase = RestoreSessionUseCase(fakeRepo)

        val result = useCase()

        assertTrue(result.isSuccess)
        assertEquals("Andrzej", result.getOrNull()?.name)
    }

    @Test
    fun `returns null when no active session stored`() = runTest {
        val fakeRepo = FakeUserDataRepo().apply { activeUser = null }
        val useCase = RestoreSessionUseCase(fakeRepo)

        val result = useCase()

        assertTrue(result.isSuccess)
        assertNull(result.getOrNull())
    }
}
