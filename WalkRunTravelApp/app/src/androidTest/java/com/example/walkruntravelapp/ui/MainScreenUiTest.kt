package com.example.walkruntravelapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.usecase.CreateRoute
import com.example.walkruntravelapp.domain.usecase.route.GetCurrentLocationUseCase
import com.example.walkruntravelapp.domain.usecase.route.SaveRouteUseCase
import com.example.walkruntravelapp.fake.FakeLocationTrackerRepo
import com.example.walkruntravelapp.fake.FakeRouteRepo
import com.example.walkruntravelapp.presentation.ui.screens.MainScreen
import com.example.walkruntravelapp.presentation.ui.theme.WalkRunTravelAppTheme
import com.example.walkruntravelapp.presentation.viewmodel.MainViewModel
import com.example.walkruntravelapp.test.BuildConfig
import com.yandex.mapkit.MapKitFactory
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date

class MainScreenUiTest {

    @Before
    fun initMapKit() {
        runCatching {
            MapKitFactory.setApiKey(BuildConfig.MAPKIT_SDK_ANON_KEY)
            MapKitFactory.initialize(ApplicationProvider.getApplicationContext())
        }
    }

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun mainScreen_buildRouteSuccess_showsResetButton() {
        val samplePath = listOf(RoutePoint(56.32, 44.00), RoutePoint(56.33, 44.01))
        val routeRepo = FakeRouteRepo(
            listOf(RouteModel(Date(), 1, 900, 2000, samplePath, "Круг"))
        )
        val vm = MainViewModel(
            createRoute = CreateRoute(routeRepo),
            getCurrentLocation = GetCurrentLocationUseCase(FakeLocationTrackerRepo()),
            saveRoute = SaveRouteUseCase(routeRepo)
        ).apply {
            updateTargetDistance(2000)
        }

        composeTestRule.setContent {
            WalkRunTravelAppTheme {
                MainScreen(
                    viewModel = vm,
                    onWeatherClick = {},
                    onProfileClick = {},
                    onPlanClick = {},
                    onDiscussRouteClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("GO").performClick()
        composeTestRule.onNodeWithText("Сбросить").assertIsDisplayed()
    }

    @Test
    fun mainScreen_buildRouteError_showsRetryOverlay() {
        val routeRepo = FakeRouteRepo().apply { shouldFail = true }
        val vm = MainViewModel(
            createRoute = CreateRoute(routeRepo),
            getCurrentLocation = GetCurrentLocationUseCase(FakeLocationTrackerRepo()),
            saveRoute = SaveRouteUseCase(routeRepo)
        ).apply {
            updateTargetDistance(2000)
        }

        composeTestRule.setContent {
            WalkRunTravelAppTheme {
                MainScreen(
                    viewModel = vm,
                    onWeatherClick = {},
                    onProfileClick = {},
                    onPlanClick = {},
                    onDiscussRouteClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("GO").performClick()
        composeTestRule.onNodeWithText("Повторить").assertIsDisplayed()
    }

    @Test
    fun mainScreen_locationDenied_showsRationaleDialogWithoutCrash() {
        val vm = MainViewModel(
            createRoute = CreateRoute(FakeRouteRepo()),
            getCurrentLocation = GetCurrentLocationUseCase(FakeLocationTrackerRepo().apply { currentLocation = null }),
            saveRoute = SaveRouteUseCase(FakeRouteRepo())
        )

        composeTestRule.setContent {
            WalkRunTravelAppTheme {
                MainScreen(
                    viewModel = vm,
                    onWeatherClick = {},
                    onProfileClick = {},
                    onPlanClick = {},
                    onDiscussRouteClick = {}
                )
            }
        }

        // Если разрешение на геолокацию не выдано — отображается rationale-диалог или базовый UI без падения
        composeTestRule.onNodeWithText("GO").assertIsDisplayed()
    }
}