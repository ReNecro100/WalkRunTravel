package com.example.walkruntravelapp.presentation.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.walkruntravelapp.R
import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.presentation.ui.components.*
import com.example.walkruntravelapp.presentation.ui.state.PlanDayItem
import com.example.walkruntravelapp.presentation.viewmodel.PlanViewModel

@Composable
fun PlanScreen(
    viewModel: PlanViewModel,
    currentUser: UserDataModel?,
    onWeatherClick: () -> Unit,
    onProfileClick: () -> Unit,
    onBackClick: () -> Unit,
    onStartDayRoute: (distanceMeters: Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(currentUser) {
        currentUser?.let { viewModel.setUser(it) }
    }

    Scaffold(
        topBar = {
            WalkRunTopBar(
                mode = TopBarMode.WEATHER_PROFILE,
                onWeatherClick = onWeatherClick,
                onProfileClick = onProfileClick
            )
        },
        bottomBar = {
            PlanBottomBar(
                isGoEnabled = state.user?.doesRunningPlan == true,
                onBackClick = onBackClick,
                onGoClick = {
                    val distance = viewModel.getCurrentDayDistanceMeters()
                    onStartDayRoute(distance)
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading -> LoadingContent()
                state.errorMessage != null -> ErrorContent(
                    message = state.errorMessage!!,
                    onRetryClick = { viewModel.clearError() }
                )
                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.plan_current_level),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.currentLevel.toString(),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.daysList) { dayItem ->
                                PlanDayRow(
                                    item = dayItem,
                                    isCurrentDay = dayItem.dayNumber == state.currentDay,
                                    isCompleted = dayItem.dayNumber < state.currentDay
                                )
                            }
                        }

                        val isSubscribed = state.user?.doesRunningPlan == true

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { viewModel.subscribeToPlan() },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSubscribed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 42.dp)
                        ) {
                            Text(
                                text = if (isSubscribed) stringResource(R.string.plan_unsubscribe) else stringResource(R.string.plan_subscribe),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSubscribed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }

                    }
                }
            }
        }
    }
}

@Composable
private fun PlanDayRow(
    item: PlanDayItem,
    isCurrentDay: Boolean,
    isCompleted: Boolean
) {
    val borderColor = when {
        isCurrentDay -> MaterialTheme.colorScheme.primary
        isCompleted -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(if (isCurrentDay) 2.dp else 1.dp, borderColor),
        color = if (isCurrentDay) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.plan_day_format, item.dayNumber),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (isCurrentDay) FontWeight.Bold else FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = if (item.distanceMeters >= 1000) {
                    stringResource(R.string.distance_km_format, item.distanceMeters / 1000.0)
                } else {
                    stringResource(R.string.distance_m_format, item.distanceMeters)
                },
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PlanBottomBar(
    isGoEnabled: Boolean,
    onBackClick: () -> Unit,
    onGoClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomCircleButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                label = stringResource(R.string.action_back),
                onClick = onBackClick
            )

            Button(
                onClick = onGoClick,
                enabled = isGoEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 32.dp, vertical = 8.dp),
                modifier = Modifier.defaultMinSize(minHeight = 42.dp)
            ) {
                Text(
                    text = stringResource(R.string.action_go),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                )
            }

            Spacer(modifier = Modifier.width(44.dp))
        }
    }
}