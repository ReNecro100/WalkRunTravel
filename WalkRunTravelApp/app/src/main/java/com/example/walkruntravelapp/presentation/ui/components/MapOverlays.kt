package com.example.walkruntravelapp.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.walkruntravelapp.R
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.presentation.ui.state.MainScreenState
import com.example.walkruntravelapp.presentation.viewmodel.MainViewModel

enum class MainOverlayType {
    NONE,
    MODE_SELECT,    // Выбор режима: Прогулка, Пробежка, Поездка
    OPTIONS_MENU,   // Меню опций: План (для бега), Длина/время, Метки
    RANGE_TIME,     // Настройка длины/времени и формы (Круг / Линия)
    PLACE_PIN,      // Режим расстановки меток по тапу на карту
    SETUP_PIN       // Редактирование выбранной метки (Название и Длительность)
}

/**
 * 1. Панель выбора режима передвижения (Прогулка / Пробежка / Поездка)
 */
@Composable
fun ModeSelectOverlay(
    selectedType: Int,
    onSelectType: (Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Выберите режим",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomCircleButton(
                    icon = painterResource(R.drawable.ic_walk),
                    label = "Прогулка",
                    isHighlighted = selectedType == 1,
                    onClick = { onSelectType(1) }
                )
                BottomCircleButton(
                    icon = painterResource(R.drawable.ic_run),
                    label = "Пробежка",
                    isHighlighted = selectedType == 2,
                    onClick = { onSelectType(2) }
                )
                BottomCircleButton(
                    icon = painterResource(R.drawable.ic_travel),
                    label = "Поездка",
                    isHighlighted = selectedType == 3,
                    onClick = { onSelectType(3) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Обратно",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.clickable(onClick = onBackClick)
            )
        }
    }
}

/**
 * 2. Меню параметров маршрута (План / Длина-время / Метки)
 */
@Composable
fun ModeOptionsOverlay(
    selectedMovementType: Int,
    onPlanClick: () -> Unit,
    onRangeTimeClick: () -> Unit,
    onPinsClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Кнопка "План" отображается только в режиме "Пробежка" (type == 2)
                if (selectedMovementType == 2) {
                    BottomCircleButton(
                        icon = Icons.Default.DateRange,
                        label = "План",
                        onClick = onPlanClick
                    )
                }

                BottomCircleButton(
                    icon = Icons.Default.Edit,
                    label = "Длина/время",
                    onClick = onRangeTimeClick
                )

                BottomCircleButton(
                    icon = Icons.Default.LocationOn,
                    label = "Метки",
                    onClick = onPinsClick
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Обратно",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.clickable(onClick = onBackClick)
            )
        }
    }
}

/**
 * 3. Панель настройки длины/времени и формы маршрута (RANGETime page)
 */
@Composable
fun RangeTimeOverlay(
    state: MainScreenState,
    viewModel: MainViewModel,
    onBuildClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isDistanceMode by remember { mutableStateOf(true) }
    var inputValue by remember {
        mutableStateOf(
            if (state.targetDistanceMeters != null) {
                (state.targetDistanceMeters / 1000.0).toString()
            } else {
                state.targetTimeMinutes?.toString().orEmpty()
            }
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Переключатель: Длина (км) / Время (мин)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ToggleChipButton(
                    text = "Длина",
                    selected = isDistanceMode,
                    onClick = {
                        isDistanceMode = true
                        inputValue = ""
                        viewModel.updateTargetTime(null)
                    },
                    modifier = Modifier.weight(1f)
                )
                ToggleChipButton(
                    text = "Время",
                    selected = !isDistanceMode,
                    onClick = {
                        isDistanceMode = false
                        inputValue = ""
                        viewModel.updateTargetDistance(null)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Поле ввода значения
            OutlinedTextField(
                value = inputValue,
                onValueChange = { raw ->
                    inputValue = raw
                    val num = raw.replace(",", ".").toDoubleOrNull()
                    if (isDistanceMode) {
                        viewModel.updateTargetDistance(num?.let { (it * 1000).toInt() })
                        viewModel.updateTargetTime(null)
                    } else {
                        viewModel.updateTargetTime(num?.toInt())
                        viewModel.updateTargetDistance(null)
                    }
                },
                placeholder = {
                    Text(
                        text = if (isDistanceMode) "Дистанция (км)" else "Время (мин)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Переключатель формы пути: Круг / Линия
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ToggleChipButton(
                    text = "Круг",
                    selected = state.routeType == "Круг",
                    onClick = { viewModel.selectRouteType("Круг") },
                    modifier = Modifier.weight(1f)
                )
                ToggleChipButton(
                    text = "Линия",
                    selected = state.routeType == "Линия",
                    onClick = { viewModel.selectRouteType("Линия") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onBuildClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.secondary
                ),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(text = "Построить", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Обратно",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.clickable(onClick = onBackClick)
            )
        }
    }
}
/**
•
4. Панель редактирования выбранной метки (SetupPin page)
 */
@Composable
fun SetupPinOverlay(
    pinIndex: Int,
    pin: RoutePoint,
    onSavePin: (name: String, durationMinutes: Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember(pinIndex, pin) { mutableStateOf(pin.name.orEmpty()) }
    var durationText by remember(pinIndex, pin) {
        mutableStateOf(pin.duration?.takeIf { it > 0 }?.toString().orEmpty())
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Настройка метки #${pinIndex + 1}",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            WrtTextField(
                    value = name,
            onValueChange = { name = it },
            placeholder = "Название"
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                    value = durationText,
            onValueChange = { durationText = it },
            placeholder = {
                Text(
                    text = "Длительность (мин)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    onSavePin(name.ifBlank { "Метка ${pinIndex + 1}" }, durationText.toIntOrNull() ?: 0)
                    onClose()
                },
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.secondary
            ),
            shape = RoundedCornerShape(6.dp)
            ) {
            Text(text = "Сохранить метку", style = MaterialTheme.typography.labelLarge)
        }
        }
    }
}
/**
• Нижняя панель специально для режима меток (PlacePin / SetupPin)
 */
@Composable
fun PinsBottomBar(
    hasSelectedPin: Boolean,
    onBackClick: () -> Unit,
    onBuildClick: () -> Unit,
    onDeleteActionClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomCircleButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                label = "Обратно",
                onClick = onBackClick
            )
            Button(
                    onClick = onBuildClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.secondary
            ),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.height(40.dp)
            ) {
            Text(
                text = "Построить",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
            BottomCircleButton(
                icon = Icons.Default.Delete,
            label = if (hasSelectedPin) "Удалить метку" else "Удалить все",
            isHighlighted = true,
            onClick = onDeleteActionClick
            )
        }
    }
}
@Composable
private fun ToggleChipButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            contentColor = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
        ),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            textAlign = TextAlign.Center
        )
    }
}