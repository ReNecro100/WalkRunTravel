package com.example.walkruntravelapp.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.walkruntravelapp.R
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.presentation.ui.state.MainScreenState
import com.example.walkruntravelapp.presentation.viewmodel.MainViewModel

enum class MainOverlayType {
    NONE,
    MODE_SELECT,    // Выпадающий список над "Режим" (Прогулка / Пробежка / Поездка)
    OPTIONS_MENU,   // Выпадающий список над "Меню" (План / Длина-время / Метки)
    RANGE_TIME,     // Центральная панель настройки длины/времени и формы
    PLACE_PIN,      // Режим расстановки меток
    SETUP_PIN       // Редактирование выбранной метки (Название / Длительность)
}

/**
 * 1. Выпадающий список режимов (ModeSelect page — над правой кнопкой "Режим")
 */
@Composable
fun ModeSelectOverlay(
    selectedType: Int,
    onSelectType: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.width(175.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OptionPillItem(
            text = "Прогулка",
            selected = selectedType == 1,
            iconPainter = painterResource(R.drawable.ic_walk),
            iconOnLeft = true,
            onClick = { onSelectType(1) }
        )
        OptionPillItem(
            text = "Пробежка",
            selected = selectedType == 2,
            iconPainter = painterResource(R.drawable.ic_run),
            iconOnLeft = true,
            onClick = { onSelectType(2) }
        )
        OptionPillItem(
            text = "Поездка",
            selected = selectedType == 3,
            iconPainter = painterResource(R.drawable.ic_travel),
            iconOnLeft = true,
            onClick = { onSelectType(3) }
        )
    }
}

/**
 * 2. Выпадающий список опций (Walk/Run/TravelModeOptions — над левой кнопкой "Меню")
 */
@Composable
fun ModeOptionsOverlay(
    selectedMovementType: Int,
    onPlanClick: () -> Unit,
    onRangeTimeClick: () -> Unit,
    onPinsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.width(175.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (selectedMovementType == 2) {
            OptionPillItem(
                text = "План",
                selected = false,
                iconVector = Icons.Default.DateRange,
                iconOnLeft = false,
                onClick = onPlanClick
            )
        }
        OptionPillItem(
            text = "Длина/время",
            selected = false,
            iconPainter = painterResource(R.drawable.ic_time),
            iconOnLeft = false,
            onClick = onRangeTimeClick
        )
        OptionPillItem(
            text = "Метки",
            selected = false,
            iconVector = Icons.Default.LocationOn,
            iconOnLeft = false,
            onClick = onPinsClick
        )
    }
}

/**
 * 3. Центральный блок настройки длины/времени и формы (RANGETime page)
 */
@Composable
fun RangeTimeOverlay(
    state: MainScreenState,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var isDistanceMode by remember { mutableStateOf(true) }
    val isTravel = state.selectedMovementType == 3
    var inputValue by remember(state.selectedMovementType) {
        mutableStateOf(
            if (state.targetDistanceMeters != null) {
                (state.targetDistanceMeters / 1000.0).toString()
            } else {
                state.targetTimeMinutes?.let { mins ->
                    if (isTravel) (mins / 420).coerceAtLeast(1).toString() else mins.toString()
                }.orEmpty()
            }
        )
    }

    Column(
        modifier = modifier.width(230.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Ряд 1: Длина / Время
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OptionPillItem(
                text = "Длина",
                selected = isDistanceMode,
                iconPainter = painterResource(R.drawable.ic_run),
                iconOnLeft = true,
                onClick = {
                    isDistanceMode = true
                    inputValue = ""
                    viewModel.updateTargetTime(null)
                },
                modifier = Modifier.weight(1f)
            )
            OptionPillItem(
                text = "Время",
                selected = !isDistanceMode,
                iconPainter = painterResource(R.drawable.ic_time),
                iconOnLeft = false,
                onClick = {
                    isDistanceMode = false
                    inputValue = ""
                    viewModel.updateTargetDistance(null)
                },
                modifier = Modifier.weight(1f)
            )
        }

        // Ряд 2: Поле "Значение (в км)" / "Значение (в мин)" с крестиком очистки
        Surface(
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 3.dp
        ) {
            OutlinedTextField(
                value = inputValue,
                onValueChange = { raw ->
                    inputValue = raw
                    val num = raw.replace(",", ".").toDoubleOrNull()
                    if (isDistanceMode) {
                        viewModel.updateTargetDistance(num?.let { (it * 1000).toInt() })
                        viewModel.updateTargetTime(null)
                    } else {
                        val minutes = num?.toInt()?.let { if (isTravel) it * 420 else it }
                        viewModel.updateTargetTime(minutes)
                        viewModel.updateTargetDistance(null)
                    }
                },
                placeholder = {
                    Text(
                        text = when {
                            isDistanceMode -> "Значение (в км)"
                            isTravel -> "Значение (в дн.)"
                            else -> "Значение (в мин)"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                    )
                },
                trailingIcon = {
                    if (inputValue.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Очистить",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier
                                .size(16.dp)
                                .clickable {
                                    inputValue = ""
                                    viewModel.updateTargetDistance(null)
                                    viewModel.updateTargetTime(null)
                                }
                        )
                    }
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            )
        }

        // Ряд 3: Круг / Линия
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OptionPillItem(
                text = "Круг",
                selected = state.routeType == "Круг",
                iconPainter = painterResource(R.drawable.ic_loop),
                iconOnLeft = true,
                onClick = { viewModel.selectRouteType("Круг") },
                modifier = Modifier.weight(1f)
            )
            OptionPillItem(
                text = "Линия",
                selected = state.routeType == "Линия",
                iconPainter = painterResource(R.drawable.ic_line),
                iconOnLeft = false,
                onClick = { viewModel.selectRouteType("Линия") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * 4. Панель редактирования метки по центру карты (SetupPin page)
 */
@Composable
fun SetupPinOverlay(
    pinIndex: Int,
    pin: RoutePoint,
    onSavePin: (name: String, durationMinutes: Int) -> Unit,
    onClose: () -> Unit,
    onSetAsStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember(pinIndex, pin) { mutableStateOf(pin.name.orEmpty()) }
    var durationText by remember(pinIndex, pin) {
        mutableStateOf(pin.duration?.takeIf { it > 0 }?.toString().orEmpty())
    }
    Column(
        modifier = modifier.width(210.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedButton(
            onClick = onSetAsStartClick,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 36.dp)
        ) {
            Text(
                text = "Сделать точкой старта",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.primary
            )
        }
// Поле "Название"
        CompactPinInput(
            value = name,
            onValueChange = { name = it },
            placeholder = "Название",
            onClear = { name = "" }
        )
// Поле "Длительность"
        CompactPinInput(
            value = durationText,
            onValueChange = { durationText = it },
            placeholder = "Длительность",
            isNumber = true,
            onClear = { durationText = "" }
        )
// Компактная кнопка подтверждения сохранения метки
        Surface(
            onClick = {
                onSavePin(name.ifBlank { "Метка ${pinIndex + 1}" }, durationText.toIntOrNull() ?: 0)
                onClose()
            },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface),
            shadowElevation = 4.dp,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Сохранить метку",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(6.dp)
            )
        }
    }
}
/**
• Нижний бар для режима меток (PlacePin / SetupPin — строго 3 круглые кнопки как на макете)
 */
@Composable
fun PinsBottomBar(
    onBackClick: () -> Unit,
    onDeleteAllClick: () -> Unit,
    onDeleteSelectedClick: () -> Unit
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
            BottomCircleButton(
                    icon = Icons.Default.Delete,
            label = "Удалить все метки",
            isHighlighted = true,
            onClick = onDeleteAllClick
            )
            BottomCircleButton(
            icon = Icons.Default.Clear,
            label = "Удалить метку",
            onClick = onDeleteSelectedClick
        )
        }
    }
}
/**
• Универсальная кнопка-пилюля с круглой иконкой слева или справа (как на макете Figma)
 */
@Composable
private fun OptionPillItem(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconPainter: Painter? = null,
    iconVector: ImageVector? = null,
    iconOnLeft: Boolean = true
) {
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        modifier = modifier.defaultMinSize(minHeight = 38.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (iconOnLeft) Arrangement.Start else Arrangement.End
        ) {
            if (iconOnLeft) {
                PillCircleIcon(iconPainter = iconPainter, iconVector = iconVector)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = contentColor,
                    maxLines = 1
                )
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = contentColor,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(8.dp))
                PillCircleIcon(iconPainter = iconPainter, iconVector = iconVector)
            }
        }
    }
}

@Composable
private fun PillCircleIcon(
    iconPainter: Painter?,
    iconVector: ImageVector?
) {
    Surface(
        shape = CircleShape,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.onSurface),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.size(28.dp)
    ) {
        if (iconPainter != null) {
            Image(
                painter = iconPainter,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.padding(4.dp)
            )
        } else if (iconVector != null) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(4.dp)
            )
        }
    }
}

@Composable
private fun CompactPinInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onClear: () -> Unit,
    isNumber: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                )
            },
            trailingIcon = {
                if (value.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Очистить",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier
                            .size(16.dp)
                            .clickable(onClick = onClear)
                    )
                }
            },
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            singleLine = true,
            keyboardOptions = if (isNumber) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        )
    }
}