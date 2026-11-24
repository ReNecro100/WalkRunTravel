package com.example.walkruntravelapp.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.walkruntravelapp.presentation.ui.screens.ErrorScreen
import com.example.walkruntravelapp.presentation.ui.screens.LoadingScreen
import com.example.walkruntravelapp.presentation.ui.screens.LoginPage
import com.example.walkruntravelapp.presentation.ui.screens.SignInPage
import com.example.walkruntravelapp.presentation.ui.theme.WalkRunTravelAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WalkRunTravelAppTheme {
                var currentScreen by remember { mutableStateOf("login") }

                when (currentScreen) {
                    "login" -> LoginPage(
                        onLoginClick = { _, _ -> currentScreen = "loading" },
                        onGoToSignInClick = { currentScreen = "signin" }
                    )
                    "signin" -> SignInPage(
                        onRegisterClick = { _, _, _, _ -> currentScreen = "loading" },
                        onGoToLoginClick = { currentScreen = "login" }
                    )
                    "loading" -> LoadingScreen()
                    "error" -> ErrorScreen(
                        onRetryClick = { currentScreen = "login" }
                    )
                }
            }
        }
    }
}
