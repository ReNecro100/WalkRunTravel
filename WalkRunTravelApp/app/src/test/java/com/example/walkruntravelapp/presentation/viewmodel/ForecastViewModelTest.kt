package com.example.walkruntravelapp.presentation.viewmodel

import app.cash.turbine.test
import com.example.walkruntravelapp.domain.FakeForecastRepo
import com.example.walkruntravelapp.domain.usecase.GetForecast
import com.example.walkruntravelapp.presentation.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime

class ForecastViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeForecastRepo: FakeForecastRepo
    private lateinit var viewModel: ForecastViewModel

    @Before
    fun setUp() {
        fakeForecastRepo = FakeForecastRepo()
        viewModel = ForecastViewModel(GetForecast(fakeForecastRepo))
    }

    @Test
    fun `loadForecast populates forecast and recommendationText on success`() = runTest {
        viewModel.uiState.test {
            awaitItem() // initial
            viewModel.loadForecast(LocalDateTime.of(2026, 12, 10, 12, 0))
            val loaded = expectMostRecentItem()

            assertFalse(loaded.isLoading)
            assertNull(loaded.errorMessage)
            assertEquals("Nizhny Novgorod", loaded.forecast?.city)
            assertTrue(loaded.recommendationText.isNotBlank())
        }
    }

    @Test
    fun `loadForecast sets errorMessage when repository fails`() = runTest {
        fakeForecastRepo.shouldFail = true

        viewModel.loadForecast()

        assertFalse(viewModel.uiState.value.isLoading)
        assertNotNull(viewModel.uiState.value.errorMessage)

        viewModel.clearError()
        assertNull(viewModel.uiState.value.errorMessage)
    }
}
