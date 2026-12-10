package com.example.walkruntravelapp.presentation.viewmodel

import app.cash.turbine.test
import com.example.walkruntravelapp.domain.FakeUserDataRepo
import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.usecase.SubscribeToRunningPlan
import com.example.walkruntravelapp.domain.usecase.UpdateRunningProgress
import com.example.walkruntravelapp.presentation.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date
import java.util.UUID

class PlanViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeUserRepo: FakeUserDataRepo
    private lateinit var viewModel: PlanViewModel

    private val runnerUser = UserDataModel(
        uuid = UUID.randomUUID(),
        login = "runner",
        name = "Иван",
        surname = "Бегунов",
        yandexId = null,
        email = "run@example.com",
        doesRunningPlan = false,
        runningProgress = 8, // Уровень 2, День 2
        createdAt = Date()
    )

    @Before
    fun setUp() {
        fakeUserRepo = FakeUserDataRepo()
        viewModel = PlanViewModel(
            subscribeToRunningPlan = SubscribeToRunningPlan(fakeUserRepo),
            updateRunningProgress = UpdateRunningProgress(fakeUserRepo)
        )
    }

    @Test
    fun `setUser calculates currentLevel and currentDay accurately`() = runTest {
        viewModel.setUser(runnerUser)

        assertEquals(2, viewModel.uiState.value.currentLevel)
        assertEquals(2, viewModel.uiState.value.currentDay)
        assertEquals(750, viewModel.getCurrentDayDistanceMeters())
    }

    @Test
    fun `subscribeToPlan toggles user subscription state`() = runTest {
        viewModel.setUser(runnerUser)

        viewModel.uiState.test {
            awaitItem()
            viewModel.subscribeToPlan()
            val updated = expectMostRecentItem()
            assertTrue(updated.user?.doesRunningPlan == true)
        }
    }

    @Test
    fun `completeCurrentDayWorkout increments progress and updates active day`() = runTest {
        viewModel.setUser(runnerUser)

        viewModel.completeCurrentDayWorkout()

        assertEquals(9, viewModel.uiState.value.user?.runningProgress)
        assertEquals(3, viewModel.uiState.value.currentDay)
        assertEquals(1000, viewModel.getCurrentDayDistanceMeters())
    }
}
