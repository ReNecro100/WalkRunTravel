package com.example.walkruntravelapp.presentation.viewmodel

import app.cash.turbine.test
import com.example.walkruntravelapp.domain.FakeLocationTrackerRepo
import com.example.walkruntravelapp.domain.FakeRouteRepo
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.usecase.CreateRoute
import com.example.walkruntravelapp.domain.usecase.route.GetCurrentLocationUseCase
import com.example.walkruntravelapp.domain.usecase.route.SaveRouteUseCase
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
import java.util.Date

class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRouteRepo: FakeRouteRepo
    private lateinit var fakeLocationRepo: FakeLocationTrackerRepo
    private lateinit var viewModel: MainViewModel

    private val samplePath = listOf(RoutePoint(56.32, 44.00), RoutePoint(56.33, 44.01))

    @Before
    fun setUp() {
        fakeRouteRepo = FakeRouteRepo(
            listOf(RouteModel(Date(), 1, 900, 2000, samplePath, "Круг"))
        )
        fakeLocationRepo = FakeLocationTrackerRepo()
        viewModel = MainViewModel(
            createRoute = CreateRoute(fakeRouteRepo),
            getCurrentLocation = GetCurrentLocationUseCase(fakeLocationRepo),
            saveRoute = SaveRouteUseCase(fakeRouteRepo)
        )
    }

    @Test
    fun `loadCurrentLocation updates currentLocation in uiState`() = runTest {
        viewModel.loadCurrentLocation()

        assertEquals(56.326887, viewModel.uiState.value.currentLocation?.latitude ?: 0.0, 0.0001)
    }

    @Test
    fun `pin management adds updates and removes pins correctly`() = runTest {
        viewModel.addPin(56.32, 44.00)
        viewModel.addPin(56.33, 44.01)
        assertEquals(2, viewModel.uiState.value.pins.size)

        viewModel.updatePin(0, "Кремль", 25)
        assertEquals("Кремль", viewModel.uiState.value.pins[0].name)
        assertEquals(25, viewModel.uiState.value.pins[0].duration)

        viewModel.removePin(1)
        assertEquals(1, viewModel.uiState.value.pins.size)

        viewModel.clearAllPins()
        assertTrue(viewModel.uiState.value.pins.isEmpty())
    }

    @Test
    fun `generateRoute emits route on success`() = runTest {
        viewModel.selectMovementType(2)
        viewModel.selectRouteType("Линия")
        viewModel.updateTargetDistance(2000)

        viewModel.uiState.test {
            awaitItem()
            viewModel.generateRoute()
            val state = expectMostRecentItem()
            assertFalse(state.isLoading)
            assertNotNull(state.currentRoute)
            assertEquals("Линия", state.currentRoute?.pathType)
        }
    }

    @Test
    fun `generateRoute sets errorMessage on failure`() = runTest {
        fakeRouteRepo.shouldFail = true
        viewModel.updateTargetDistance(2000)

        viewModel.generateRoute()

        assertNotNull(viewModel.uiState.value.errorMessage)
        assertNull(viewModel.uiState.value.currentRoute)
    }

    @Test
    fun `toggleTracking saves route when stopping active workout`() = runTest {
        viewModel.updateTargetDistance(2000)
        viewModel.generateRoute()

        viewModel.toggleTracking() // start
        assertTrue(viewModel.uiState.value.isTracking)

        viewModel.toggleTracking() // stop & save
        assertFalse(viewModel.uiState.value.isTracking)
        assertEquals(1, fakeRouteRepo.savedRoutes.size)
    }
}
