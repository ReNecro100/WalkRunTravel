package com.example.walkruntravelapp.presentation.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.walkruntravelapp.R
import com.example.walkruntravelapp.domain.model.ForecastModel
import com.example.walkruntravelapp.domain.model.HourlyForecast
import com.example.walkruntravelapp.presentation.ui.components.*
import com.example.walkruntravelapp.presentation.ui.theme.LocalExtendedColors
import com.example.walkruntravelapp.presentation.viewmodel.ForecastViewModel
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private data class WeatherVisualStyle(
    @DrawableRes val iconRes: Int,
    val message: String,
    val bannerColor: Color,
    val bannerTextColor: Color
)

@Composable
private fun mapConditionToStyle(
    condition: String,
    temp: Double = 15.0,
    windSpeed: Double = 3.0
): WeatherVisualStyle {
    val text = condition.lowercase()
    return when {
        "гроз" in text -> WeatherVisualStyle(
            iconRes = R.drawable.ic_storm,
            message = stringResource(R.string.weather_rec_storm),
            bannerColor = MaterialTheme.colorScheme.error,
            bannerTextColor = MaterialTheme.colorScheme.onError
        )
        "дожд" in text || "морос" in text || "ливен" in text -> WeatherVisualStyle(
            iconRes = R.drawable.ic_rainy,
            message = stringResource(R.string.weather_rec_rain),
            bannerColor = MaterialTheme.colorScheme.error,
            bannerTextColor = MaterialTheme.colorScheme.onError
        )
        "снег" in text || "метел" in text || "крупа" in text || "поземок" in text -> WeatherVisualStyle(
            iconRes = R.drawable.ic_snowy,
            message = stringResource(R.string.weather_rec_snow),
            bannerColor = MaterialTheme.colorScheme.primary,
            bannerTextColor = MaterialTheme.colorScheme.onPrimary
        )
        "облач" in text || "пасмурн" in text || "туман" in text || "дымк" in text -> WeatherVisualStyle(
            iconRes = R.drawable.ic_cloudy,
            message = if (windSpeed > 8.0) {
                stringResource(R.string.weather_rec_cloudy_windy)
            } else {
                stringResource(R.string.weather_rec_cloudy)
            },
            bannerColor = LocalExtendedColors.current.success,
            bannerTextColor = LocalExtendedColors.current.onSuccess
        )
        else -> WeatherVisualStyle(
            iconRes = R.drawable.ic_sunny,
            message = when {
                temp > 28.0 -> stringResource(R.string.weather_rec_hot)
                temp < 0.0 -> stringResource(R.string.weather_rec_frost)
                else -> stringResource(R.string.weather_rec_good)
            },
            bannerColor = LocalExtendedColors.current.success,
            bannerTextColor = LocalExtendedColors.current.onSuccess
        )
    }
}

private fun formatTemp(temp: Double): String {
    val rounded = temp.roundToInt()
    return if (rounded > 0) "+$rounded°" else "$rounded°"
}

@Composable
fun ForecastScreen(
    viewModel: ForecastViewModel,
    onBackClick: () -> Unit,
    onProfileClick: () -> Unit,
    onBuildRouteClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadForecast()
    }

    val currentForecast = state.forecast
    val currentStyle = currentForecast?.let {
        mapConditionToStyle(it.condition, it.temperature, it.windSpeed)
    }

    Scaffold(
        topBar = {
            WalkRunTopBar(
                mode = TopBarMode.BACK_PROFILE,
                onBackClick = onBackClick,
                onProfileClick = onProfileClick
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Верхний баннер рекомендации
            if (currentStyle != null && !state.isLoading && state.errorMessage == null) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Surface(
                        color = currentStyle.bannerColor,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = currentStyle.message,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = currentStyle.bannerTextColor,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(32.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Главная карточка текущей погоды
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 320.dp),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        state.isLoading -> LoadingContent()
                        state.errorMessage != null -> ErrorContent(
                            message = state.errorMessage!!,
                            onRetryClick = { viewModel.loadForecast() }
                        )
                        currentForecast != null && currentStyle != null -> {
                            MainForecastCardContent(
                                forecast = currentForecast,
                                iconRes = currentStyle.iconRes
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Три нижние карточки почасового прогноза
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 165.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val hourlyItems = currentForecast?.hourlyForecast?.take(3).orEmpty()

                for (i in 0 until 3) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 165.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                state.isLoading -> {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                state.errorMessage != null -> Unit
                                i < hourlyItems.size -> {
                                    HourlyForecastItemContent(item = hourlyItems[i])
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Нижняя кнопка "Построить маршрут"
            Button(
                onClick = onBuildRouteClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                        shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.action_build_route),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp)
                )
            }
        }
    }
}
@Composable
private fun MainForecastCardContent(
    forecast: ForecastModel,
    @DrawableRes iconRes: Int
) {
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.ic_wind),
                    contentDescription = stringResource(R.string.weather_wind_cd),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(36.dp),
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.weather_wind_speed_format, forecast.windSpeed.roundToInt()),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = forecast.time.format(timeFormatter),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.ic_humidity),
                    contentDescription = stringResource(R.string.weather_humidity_cd),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(36.dp),
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.weather_humidity_format, forecast.humidity.roundToInt()),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Image(
            painter = painterResource(iconRes),
            contentDescription = forecast.condition,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(165.dp),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatTemp(forecast.temperature),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 72.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = forecast.city,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}
@Composable
private fun HourlyForecastItemContent(item: HourlyForecast) {
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val style = mapConditionToStyle(item.condition)
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = item.time.format(timeFormatter),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
        Image(
            painter = painterResource(style.iconRes),
            contentDescription = item.condition,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(70.dp),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface)
        )
        Text(
            text = formatTemp(item.temperature),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 26.sp,
                fontWeight = FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}