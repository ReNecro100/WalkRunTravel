package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeUserDataRepo
import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.usecase.auth.SignInUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date
import java.util.UUID

class SignInUseCaseTest {

    private val newUser = UserDataModel(
        uuid = UUID.randomUUID(),
        login = "new_user",
        name = "Иван",
        surname = "Петров",
        yandexId = null,
        email = "new@example.com",
        doesRunningPlan = false,
        runningProgress = 0,
        createdAt = Date()
    )

    @Test
    fun `registers user and returns created profile`() = runTest {
        val fakeRepo = FakeUserDataRepo()
        val useCase = SignInUseCase(fakeRepo)

        val result = useCase(newUser, "secret123")

        assertTrue(result.isSuccess)
        assertEquals("new@example.com", result.getOrNull()?.email)
    }

    @Test
    fun `returns failure when registration fails`() = runTest {
        val fakeRepo = FakeUserDataRepo().apply { shouldFail = true }
        val useCase = SignInUseCase(fakeRepo)

        val result = useCase(newUser, "secret123")

        assertTrue(result.isFailure)
    }
}
