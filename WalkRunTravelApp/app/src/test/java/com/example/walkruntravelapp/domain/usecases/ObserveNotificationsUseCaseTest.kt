package com.example.walkruntravelapp.domain.usecases

import app.cash.turbine.test
import com.example.walkruntravelapp.domain.FakeSettingsRepo
import com.example.walkruntravelapp.domain.usecase.settings.ObserveNotificationsUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveNotificationsUseCaseTest {

    @Test
    fun `emits notifications preference changes`() = runTest {
        val fakeRepo = FakeSettingsRepo()
        val useCase = ObserveNotificationsUseCase(fakeRepo)

        useCase().test {
            assertTrue(awaitItem())

            fakeRepo.setNotificationsEnabled(false)
            assertFalse(awaitItem())
        }
    }
}
