package com.example.walkruntravelapp.presentation.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.walkruntravelapp.R
import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.presentation.ui.components.*
import com.example.walkruntravelapp.presentation.ui.state.AuthScreenState
import com.example.walkruntravelapp.presentation.viewmodel.AuthViewModel

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onAuthSuccess: (UserDataModel) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.currentUser) {
        state.currentUser?.let { user ->
            onAuthSuccess(user)
        }
    }

    Scaffold(
        topBar = { WalkRunTopBar(mode = TopBarMode.NONE) },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading -> LoadingContent()
                state.errorMessage != null -> ErrorContent(
                    message = state.errorMessage!!,
                    onRetryClick = { viewModel.clearError() }
                )
                state.isSignInMode -> SignInPageContent(state = state, viewModel = viewModel)
                else -> LoginPageContent(state = state, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun LoginPageContent(
    state: AuthScreenState,
    viewModel: AuthViewModel
) {
    val yandexCd = stringResource(R.string.auth_yandex_cd)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.auth_login_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(20.dp))

        WrtTextField(
            value = state.login,
            onValueChange = viewModel::updateLogin,
            placeholder = stringResource(R.string.auth_login)
        )
        Spacer(modifier = Modifier.height(10.dp))

        WrtTextField(
            value = state.password,
            onValueChange = viewModel::updatePassword,
            placeholder = stringResource(R.string.auth_password),
            isPassword = true
        )
        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = { viewModel.logIn() },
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
                text = stringResource(R.string.auth_login_button),
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.auth_no_account),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.clickable { viewModel.switchAuthMode() }
        )

        Spacer(modifier = Modifier.height(18.dp))
        OutlinedButton(
            onClick = { viewModel.logInWithYandex() },
            shape = CircleShape,
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.onSurface),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .size(40.dp)
                .semantics { contentDescription = yandexCd }
        ) {
            Text(
                text = "Я",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SignInPageContent(
    state: AuthScreenState,
    viewModel: AuthViewModel
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.auth_register_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(20.dp))

        WrtTextField(
            value = state.name,
            onValueChange = viewModel::updateName,
            placeholder = stringResource(R.string.auth_name)
        )
        Spacer(modifier = Modifier.height(10.dp))

        WrtTextField(
            value = state.surname,
            onValueChange = viewModel::updateSurname,
            placeholder = stringResource(R.string.auth_surname)
        )
        Spacer(modifier = Modifier.height(10.dp))

        WrtTextField(
            value = state.email,
            onValueChange = viewModel::updateEmail,
            placeholder = stringResource(R.string.auth_email)
        )
        Spacer(modifier = Modifier.height(10.dp))

        WrtTextField(
            value = state.password,
            onValueChange = viewModel::updatePassword,
            placeholder = stringResource(R.string.auth_password),
            isPassword = true
        )
        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = { viewModel.signIn() },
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
                text = stringResource(R.string.auth_register_button),
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.auth_has_account),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.clickable { viewModel.switchAuthMode() }
        )
    }
}