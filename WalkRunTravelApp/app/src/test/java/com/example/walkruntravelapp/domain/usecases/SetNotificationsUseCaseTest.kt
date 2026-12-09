package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeSettingsRepo
import com.example.walkruntravelapp.domain.usecase.settings.SetNotificationsUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Test

class SetNotificationsUseCaseTest {

    @Test
    fun `updates notifications preference in repository`() = runTest {
        val fakeRepo = FakeSettingsRepo()
        val useCase = SetNotificationsUseCase(fakeRepo)

        useCase(false)

        assertFalse(fakeRepo.observeNotificationsEnabled().first())
    }
}
