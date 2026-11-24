package com.example.walkruntravelapp.presentation.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.walkruntravelapp.presentation.ui.components.AuthInputField
import com.example.walkruntravelapp.presentation.ui.components.AuthTopBar

@Composable
fun SignInPage(
    onRegisterClick: (name: String, surname: String, email: String, password: String) -> Unit = { _, _, _, _ -> },
    onGoToLoginClick: () -> Unit = {}
) {
    var name by remember { mutableStateOf("") }
    var surname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Scaffold(
        topBar = { AuthTopBar() },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Создать аккаунт",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(20.dp))

                AuthInputField(value = name, onValueChange = { name = it }, placeholder = "Имя")
                Spacer(modifier = Modifier.height(10.dp))

                AuthInputField(value = surname, onValueChange = { surname = it }, placeholder = "Фамилия")
                Spacer(modifier = Modifier.height(10.dp))

                AuthInputField(value = email, onValueChange = { email = it }, placeholder = "Почта")
                Spacer(modifier = Modifier.height(10.dp))

                AuthInputField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "Пароль",
                    isPassword = true
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = { onRegisterClick(name, surname, email, password) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.secondary // Белый текст на кнопке, как на скрине
                    ),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Зарегистрироваться",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Есть аккаунт",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.clickable { onGoToLoginClick() }
                )
            }
        }
    }
}

@Composable
fun LoginPage(
    onLoginClick: (login: String, password: String) -> Unit = { _, _ -> },
    onGoToSignInClick: () -> Unit = {},
    onYandexClick: () -> Unit = {}
) {
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Scaffold(
        topBar = { AuthTopBar() },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Войти в аккаунт",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(20.dp))

                AuthInputField(value = login, onValueChange = { login = it }, placeholder = "Логин")
                Spacer(modifier = Modifier.height(10.dp))

                AuthInputField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "Пароль",
                    isPassword = true
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = { onLoginClick(login, password) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.secondary // Белый текст на кнопке, как на скрине
                    ),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Войти",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Нет аккаунта",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.clickable { onGoToSignInClick() }
                )

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedButton(
                    onClick = onYandexClick,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Text(
                        text = "Я",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
