package com.example.walkruntravelapp.presentation

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.walkruntravelapp.BuildConfig
import com.example.walkruntravelapp.domain.repository.YandexAuthBinder
import com.example.walkruntravelapp.presentation.ui.screens.*
import com.example.walkruntravelapp.presentation.ui.theme.WalkRunTravelAppTheme
import com.example.walkruntravelapp.presentation.viewmodel.*
import com.yandex.mapkit.MapKitFactory
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var yandexAuthBinder: YandexAuthBinder
    private val authViewModel: AuthViewModel by viewModels()
    private val forecastViewModel: ForecastViewModel by viewModels()
    private val mainViewModel: MainViewModel by viewModels()
    private val planViewModel: PlanViewModel by viewModels()
    private val chatViewModel: ChatViewModel by viewModels()

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val isGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (isGranted) {
            forecastViewModel.loadForecast()
            mainViewModel.loadCurrentLocation()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        MapKitFactory.setApiKey(BuildConfig.MAPKIT_SDK_ANON_KEY)
        MapKitFactory.initialize(this)
        super.onCreate(savedInstanceState)
        yandexAuthBinder.bindActivity(this)

        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        enableEdgeToEdge()
        setContent {
            WalkRunTravelAppTheme {
                val authState by authViewModel.uiState.collectAsState()
                val mainState by mainViewModel.uiState.collectAsState()
                var currentScreen by remember { mutableStateOf("main") }
                var isPlanWorkoutActive by remember { mutableStateOf(false) }
                var wasTracking by remember { mutableStateOf(false) }

                LaunchedEffect(mainState.isTracking) {
                    if (wasTracking && !mainState.isTracking && isPlanWorkoutActive) {
                        planViewModel.completeCurrentDayWorkout()
                        isPlanWorkoutActive = false
                    }
                    wasTracking = mainState.isTracking
                }

                when {
                    authState.isCheckingSession -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    authState.currentUser == null -> {
                        AuthScreen(
                            viewModel = authViewModel,
                            onAuthSuccess = { currentScreen = "main" }
                        )
                    }

                    else -> {
                        when (currentScreen) {
                            "main" -> MainScreen(
                                viewModel = mainViewModel,
                                onWeatherClick = {
                                    val start = mainState.customStartPoint
                                    forecastViewModel.loadForecast(lat = start?.lat, lon = start?.lon)
                                    currentScreen = "forecast"
                                },
                                onProfileClick = { currentScreen = "profile" },
                                onPlanClick = { currentScreen = "plan" },
                                onDiscussRouteClick = { route ->
                                    chatViewModel.startRouteDiscussion(route)
                                    currentScreen = "chat"
                                }
                            )

                            "profile" -> ProfileScreen(
                                viewModel = authViewModel,
                                onWeatherClick = {
                                    val start = mainState.customStartPoint
                                    forecastViewModel.loadForecast(lat = start?.lat, lon = start?.lon)
                                    currentScreen = "forecast"
                                },
                                onBackClick = { currentScreen = "main" },
                                onRunningPlanClick = { currentScreen = "plan" },
                                onBuildRouteClick = { currentScreen = "main" },
                                onLogoutSuccess = { currentScreen = "main" }
                            )

                            "forecast" -> ForecastScreen(
                                viewModel = forecastViewModel,
                                onBackClick = { currentScreen = "main" },
                                onProfileClick = { currentScreen = "profile" },
                                onBuildRouteClick = { currentScreen = "main" }
                            )

                            "plan" -> PlanScreen(
                                viewModel = planViewModel,
                                currentUser = authState.currentUser,
                                onWeatherClick = {
                                    val start = mainState.customStartPoint
                                    forecastViewModel.loadForecast(lat = start?.lat, lon = start?.lon)
                                    currentScreen = "forecast"
                                },
                                onProfileClick = { currentScreen = "profile" },
                                onBackClick = { currentScreen = "main" },
                                onStartDayRoute = { distanceMeters ->
                                    isPlanWorkoutActive = true
                                    mainViewModel.selectMovementType(2)
                                    mainViewModel.updateTargetDistance(distanceMeters)
                                    mainViewModel.generateRoute()
                                    currentScreen = "main"
                                }
                            )

                            "chat" -> ChatScreen(
                                viewModel = chatViewModel,
                                onWeatherClick = {
                                    val start = mainState.customStartPoint
                                    forecastViewModel.loadForecast(lat = start?.lat, lon = start?.lon)
                                    currentScreen = "forecast"
                                },
                                onProfileClick = { currentScreen = "profile" },
                                onBackClick = { currentScreen = "main" }
                            )
                        }
                    }
                }
            }

        }
    }
}
