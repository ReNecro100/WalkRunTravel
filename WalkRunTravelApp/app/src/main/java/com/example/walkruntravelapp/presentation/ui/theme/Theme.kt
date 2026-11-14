package com.example.walkruntravelapp.presentation.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

//private val DarkColorScheme = darkColorScheme(
//    primary = PrimaryDark,
//    onPrimary = OnPrimaryDark,
//    secondary = SecondaryDark,
//    onSecondary = OnSecondaryDark,
//    tertiary = TertiaryDark,
//    onTertiary = OnTertiaryDark,
//    background = BackgroundDark,
//    onBackground = OnBackgroundDark,
//    surface = SurfaceDark,
//    onSurface = OnSurfaceDark,
//    error = ErrorDark,
//    onError = OnErrorDark
//)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    tertiary = TertiaryLight,
    onTertiary = OnTertiaryLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    error = ErrorLight,
    onError = OnErrorLight
)

@Composable
fun WalkRunTravelAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme//if (darkTheme) DarkColorScheme else

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}