package com.example.walkruntravelapp.presentation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.walkruntravelapp.R

enum class TopBarMode {
    NONE,
    WEATHER_PROFILE,
    BACK_PROFILE,
    WEATHER_BACK
}

@Composable
fun WalkRunTopBar(
    mode: TopBarMode = TopBarMode.NONE,
    onWeatherClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = "WalkRunTravel",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(
                if (mode == TopBarMode.NONE) Alignment.Center else Alignment.CenterStart
            )
        )

        if (mode != TopBarMode.NONE) {
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (mode) {
                    TopBarMode.WEATHER_PROFILE -> {
                        TopBarCircleIcon(painterResource(R.drawable.ic_weather), "Погода", onWeatherClick)
                        TopBarCircleIcon(Icons.Default.Person, "Профиль", onProfileClick)
                    }
                    TopBarMode.BACK_PROFILE -> {
                        TopBarCircleIcon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", onBackClick)
                        TopBarCircleIcon(Icons.Default.Person, "Профиль", onProfileClick)
                    }
                    TopBarMode.WEATHER_BACK -> {
                        TopBarCircleIcon(painterResource(R.drawable.ic_weather), "Погода", onWeatherClick)
                        TopBarCircleIcon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", onBackClick)
                    }
                    TopBarMode.NONE -> Unit
                }
            }
        }
    }
}

// Для стандартных иконок Material (Person, ArrowBack, Menu и т.д.)
@Composable
private fun TopBarCircleIcon(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(30.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier.padding(5.dp)
        )
    }
}

// Для твоих картинок из Image Asset (ic_weather)
@Composable
private fun TopBarCircleIcon(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(30.dp)
    ) {
        Image(
            painter = icon,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier.padding(5.dp)
        )
    }
}

@Composable
fun LoadingContent(
    modifier: Modifier = Modifier,
    text: String = "Загрузка..."
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.onSurface,
            strokeWidth = 2.5.dp,
            modifier = Modifier.size(36.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ErrorContent(
    modifier: Modifier = Modifier,
    message: String = "Ошибка: Отсутствует подключение к интернету",
    onRetryClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // В ErrorContent:
        Image(
            painter = painterResource(R.drawable.ic_nointernet),
            contentDescription = "Ошибка сети",
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.error),
            modifier = Modifier.size(32.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        if (onRetryClick != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onRetryClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(text = "Повторить", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun WrtTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
            )
        },
        textStyle = MaterialTheme.typography.bodyLarge,
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(6.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
    )
}

// Для стандартных иконок Material (Menu, Clear, ArrowBack и т.д.)
@Composable
fun BottomCircleButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    isHighlighted: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Surface(
            shape = CircleShape,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface),
            color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(6.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// Для твоих картинок из Image Asset (ic_walk, ic_run, ic_travel и т.д.)
@Composable
fun BottomCircleButton(
    icon: Painter,
    label: String,
    onClick: () -> Unit,
    isHighlighted: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Surface(
            shape = CircleShape,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface),
            color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            modifier = Modifier.size(36.dp)
        ) {
            Image(
                painter = icon,
                contentDescription = label,
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(
                    if (isHighlighted) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(6.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
