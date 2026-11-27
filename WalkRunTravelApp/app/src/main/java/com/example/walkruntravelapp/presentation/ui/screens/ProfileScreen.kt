package com.example.walkruntravelapp.presentation.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.walkruntravelapp.presentation.ui.components.*
import com.example.walkruntravelapp.presentation.ui.theme.SurfaceVariantLight
import com.example.walkruntravelapp.presentation.viewmodel.AuthViewModel
import com.example.walkruntravelapp.R

@Composable
fun ProfileScreen(
    viewModel: AuthViewModel,
    onWeatherClick: () -> Unit,
    onBackClick: () -> Unit,
    onRunningPlanClick: () -> Unit,
    onBuildRouteClick: () -> Unit,
    onLogoutSuccess: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val user = state.currentUser

    Scaffold(
        topBar = {
            WalkRunTopBar(
                mode = TopBarMode.WEATHER_BACK,
                onWeatherClick = onWeatherClick,
                onBackClick = onBackClick
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (state.isLoading) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingContent()
                }
            } else {
                // Аватар пользователя
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(84.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Аватар",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (user != null) "${user.name} ${user.surname}".trim() else "Иван Иванов",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = user?.email?.ifBlank { "ivan@yandex.ru" } ?: "ivan@yandex.ru",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3 карточки статистики (Прогулки, Пробежки, Поездки)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        icon = painterResource(R.drawable.ic_walk),
                        label = "Прогулки",
                        count = state.walksCount,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = painterResource(R.drawable.ic_run),
                        label = "Пробежки",
                        count = state.runsCount,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = painterResource(R.drawable.ic_travel),
                        label = "Поездки",
                        count = state.travelsCount,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Переключатель Уведомления
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Уведомления",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Switch(
                        checked = state.notificationsEnabled,
                        onCheckedChange = viewModel::toggleNotifications,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onSurface,
                            checkedTrackColor = MaterialTheme.colorScheme.surface,
                            checkedBorderColor = MaterialTheme.colorScheme.onSurface,
                            uncheckedThumbColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            uncheckedTrackColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Кнопка с жёлтой рамкой "План пробежек"
                OutlinedButton(
                    onClick = onRunningPlanClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "План пробежек",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Если есть ошибка (как на Error Profile page) — отображаем её перед кнопкой маршрута
                if (state.errorMessage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    ErrorContent(message = state.errorMessage!!)
                }

                Spacer(modifier = Modifier.weight(1f))
            }

            // Жёлтая кнопка "Построить маршрут" (присутствует во всех 3 состояниях профиля)
            Button(
                onClick = onBuildRouteClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.secondary
                ),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "Построить маршрут",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (!state.isLoading) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Выйти из аккаунта",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.clickable {
                        viewModel.logOut()
                        onLogoutSuccess()
                    }
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    icon: Painter, // Было ImageVector
    label: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = SurfaceVariantLight
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    painter = icon, // Было imageVector = icon
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(6.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
