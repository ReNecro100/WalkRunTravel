package com.example.walkruntravelapp.presentation

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.walkruntravelapp.BuildConfig
import com.example.walkruntravelapp.presentation.ui.screens.AuthScreen
import com.example.walkruntravelapp.presentation.ui.screens.ForecastScreen
import com.example.walkruntravelapp.presentation.ui.screens.MainScreen
import com.example.walkruntravelapp.presentation.ui.screens.ProfileScreen
import com.example.walkruntravelapp.presentation.ui.theme.WalkRunTravelAppTheme
import com.example.walkruntravelapp.presentation.viewmodel.AuthViewModel
import com.example.walkruntravelapp.presentation.viewmodel.ForecastViewModel
import com.example.walkruntravelapp.presentation.viewmodel.MainViewModel
import com.yandex.mapkit.MapKitFactory
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val forecastViewModel: ForecastViewModel by viewModels()
    private val mainViewModel: MainViewModel by viewModels()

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
                // После входа открываем сразу главный экран с картой ("main")
                var currentScreen by remember { mutableStateOf("auth") }

                when (currentScreen) {
                    "auth" -> AuthScreen(
                        viewModel = authViewModel,
                        onAuthSuccess = { currentScreen = "main" }
                    )

                    "main" -> MainScreen(
                        viewModel = mainViewModel,
                        onWeatherClick = { currentScreen = "forecast" },
                        onProfileClick = { currentScreen = "profile" },
                        onPlanClick = { /* Следующим шагом подключим PlanScreen */ },
                        onDiscussRouteClick = { /* Следующим шагом подключим ChatScreen */ }
                    )

                    "profile" -> ProfileScreen(
                        viewModel = authViewModel,
                        onWeatherClick = { currentScreen = "forecast" },
                        onBackClick = { currentScreen = "main" },
                        onRunningPlanClick = { /* Следующим шагом подключим PlanScreen */ },
                        onBuildRouteClick = { currentScreen = "main" },
                        onLogoutSuccess = { currentScreen = "auth" }
                    )

                    "forecast" -> ForecastScreen(
                        viewModel = forecastViewModel,
                        onBackClick = { currentScreen = "main" },
                        onProfileClick = { currentScreen = "profile" },
                        onBuildRouteClick = { currentScreen = "main" }
                    )
                }
            }
        }
    }
}




//-- Разрешаем авторизованным пользователям добавлять свой профиль
//CREATE POLICY "Users can insert own profile"
//ON public.profiles FOR INSERT
//TO authenticated
//WITH CHECK (auth.uid() = id);
//
//-- Разрешаем пользователям читать свой профиль при входе
//CREATE POLICY "Users can select own profile"
//ON public.profiles FOR SELECT
//TO authenticated
//USING (auth.uid() = id);

