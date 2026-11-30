package com.example.walkruntravelapp.presentation

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.walkruntravelapp.BuildConfig
import com.example.walkruntravelapp.presentation.ui.screens.*
import com.example.walkruntravelapp.presentation.ui.theme.WalkRunTravelAppTheme
import com.example.walkruntravelapp.presentation.viewmodel.*
import com.yandex.mapkit.MapKitFactory
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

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

        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        enableEdgeToEdge()
        setContent {
            WalkRunTravelAppTheme {
                var currentScreen by remember { mutableStateOf("auth") }
                val authState by authViewModel.uiState.collectAsState()

                when (currentScreen) {
                    "auth" -> AuthScreen(
                        viewModel = authViewModel,
                        onAuthSuccess = { currentScreen = "main" }
                    )

                    "main" -> MainScreen(
                        viewModel = mainViewModel,
                        onWeatherClick = { currentScreen = "forecast" },
                        onProfileClick = { currentScreen = "profile" },
                        onPlanClick = { currentScreen = "plan" },
                        onDiscussRouteClick = { route ->
                            chatViewModel.startRouteDiscussion(route)
                            currentScreen = "chat"
                        }
                    )

                    "profile" -> ProfileScreen(
                        viewModel = authViewModel,
                        onWeatherClick = { currentScreen = "forecast" },
                        onBackClick = { currentScreen = "main" },
                        onRunningPlanClick = { currentScreen = "plan" },
                        onBuildRouteClick = { currentScreen = "main" },
                        onLogoutSuccess = { currentScreen = "auth" }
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
                        onWeatherClick = { currentScreen = "forecast" },
                        onProfileClick = { currentScreen = "profile" },
                        onBackClick = { currentScreen = "main" },
                        onStartDayRoute = { distanceMeters ->
                            mainViewModel.selectMovementType(2)
                            mainViewModel.updateTargetDistance(distanceMeters)
                            mainViewModel.generateRoute()
                            currentScreen = "main"
                        }
                    )

                    "chat" -> ChatScreen(
                        viewModel = chatViewModel,
                        onWeatherClick = { currentScreen = "forecast" },
                        onProfileClick = { currentScreen = "profile" },
                        onBackClick = { currentScreen = "main" }
                    )
                }
            }
        }
    }
}
