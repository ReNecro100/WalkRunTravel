package com.example.walkruntravelapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walkruntravelapp.domain.model.AppError
import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.usecase.auth.LogInUseCase
import com.example.walkruntravelapp.domain.usecase.auth.LogInWithYandexUseCase
import com.example.walkruntravelapp.domain.usecase.auth.LogOutUseCase
import com.example.walkruntravelapp.domain.usecase.auth.RestoreSessionUseCase
import com.example.walkruntravelapp.domain.usecase.auth.SignInUseCase
import com.example.walkruntravelapp.domain.usecase.route.GetUserRouteStatsUseCase
import com.example.walkruntravelapp.domain.usecase.settings.ObserveNotificationsUseCase
import com.example.walkruntravelapp.domain.usecase.settings.SetNotificationsUseCase
import com.example.walkruntravelapp.presentation.ui.state.AuthScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID
import javax.inject.Inject

/**
 * ViewModel экранов авторизации, регистрации и профиля пользователя.
 * Обеспечивает вход по логину/паролю, OAuth Яндекс ID, восстановление сессии,
 * управление уведомлениями и загрузку статистики маршрутов.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val logInUseCase: LogInUseCase,
    private val signInUseCase: SignInUseCase,
    private val logInWithYandexUseCase: LogInWithYandexUseCase,
    private val restoreSessionUseCase: RestoreSessionUseCase,
    private val logOutUseCase: LogOutUseCase,
    private val observeNotifications: ObserveNotificationsUseCase,
    private val setNotifications: SetNotificationsUseCase,
    private val getUserRouteStats: GetUserRouteStatsUseCase
) : ViewModel()
 {
    private fun checkExistingSession() {
        viewModelScope.launch {
            restoreSessionUseCase()
                .onSuccess { restoredUser ->
                    _uiState.update {
                        it.copy(
                            isCheckingSession = false,
                            currentUser = restoredUser
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            isCheckingSession = false,
                            currentUser = null
                        )
                    }
                }
        }
    }

    private val _uiState = MutableStateFlow(AuthScreenState())
    val uiState: StateFlow<AuthScreenState> = _uiState.asStateFlow()
    init {
        checkExistingSession()
        viewModelScope.launch {
            observeNotifications().collect { enabled ->
                _uiState.update { it.copy(notificationsEnabled = enabled) }
            }
        }

    }

    // Обновление полей ввода
    fun updateLogin(value: String) {
        _uiState.update { it.copy(login = value) }
    }

    fun updatePassword(value: String) {
        _uiState.update { it.copy(password = value) }
    }

    fun updateName(value: String) {
        _uiState.update { it.copy(name = value) }
    }

    fun updateSurname(value: String) {
        _uiState.update { it.copy(surname = value) }
    }

    fun updateEmail(value: String) {
        _uiState.update { it.copy(email = value) }
    }

    // Переключение между LoginPage и SignInPage
    fun switchAuthMode() {
        _uiState.update {
            it.copy(
                isSignInMode = !it.isSignInMode,
                errorMessage = null
            )
        }
    }

    // Вход в аккаунт
    fun logIn() {
        val currentState = _uiState.value
        if (currentState.login.isBlank() || currentState.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Заполните логин и пароль") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            logInUseCase(
                login = currentState.login.trim(),
                password = currentState.password
            ).onSuccess { user ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentUser = user
                    )
                }
            }.onFailure { error ->
                val msg = (error as? AppError)?.userMessage
                    ?: "Ошибка авторизации. Проверьте данные и подключение к сети."
                _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
            }
        }
    }

    // Регистрация нового аккаунта
    fun signIn() {
        val currentState = _uiState.value
        if (currentState.name.isBlank() ||
            currentState.surname.isBlank() ||
            currentState.email.isBlank() ||
            currentState.password.isBlank()
        ) {
            _uiState.update { it.copy(errorMessage = "Заполните все поля") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val newUser = UserDataModel(
                uuid = UUID.randomUUID(),
                login = currentState.email.substringBefore("@"),
                name = currentState.name.trim(),
                surname = currentState.surname.trim(),
                yandexId = null,
                email = currentState.email.trim(),
                doesRunningPlan = false,
                runningProgress = 0,
                createdAt = Date()
            )

            signInUseCase(
                user = newUser,
                password = currentState.password
            ).onSuccess { createdUser ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentUser = createdUser
                    )
                }
            }.onFailure { error ->
                val msg = (error as? AppError)?.userMessage
                    ?: "Ошибка авторизации. Проверьте данные и подключение к сети."
                _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
            }
        }
    }

    // Сброс экрана ошибки (кнопка «Повторить»)
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // Выход из аккаунта (пригодится в профиле)
    fun logOut() {
        viewModelScope.launch {
            logOutUseCase()
            _uiState.value = AuthScreenState(isCheckingSession = false)
        }
    }

     fun toggleNotifications(enabled: Boolean) {
         _uiState.update { it.copy(notificationsEnabled = enabled) }
         viewModelScope.launch {
             setNotifications(enabled)
         }
     }

     fun updateCurrentUser(user: UserDataModel) {
         _uiState.update { it.copy(currentUser = user) }
     }

    fun updateActivityStats(walks: Int, runs: Int, travels: Int) {
        _uiState.update {
            it.copy(
                walksCount = walks,
                runsCount = runs,
                travelsCount = travels
            )
        }
    }
     fun refreshUserStats() {
         viewModelScope.launch {
             getUserRouteStats()
                 .onSuccess { (walks, runs, travels) ->
                     _uiState.update {
                         it.copy(
                             walksCount = walks,
                             runsCount = runs,
                             travelsCount = travels
                         )
                     }
                 }
                 .onFailure { error ->
                     val msg = (error as? AppError)?.userMessage
                         ?: "Ошибка авторизации. Проверьте данные и подключение к сети."
                     _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                 }
         }
     }


     fun logInWithYandex() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            logInWithYandexUseCase()
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = user
                        )
                    }
                }
                .onFailure { error ->
                    if (error.message?.contains("отменена", ignoreCase = true) == true) {
                        _uiState.update { it.copy(isLoading = false) }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = error.localizedMessage ?: "Ошибка входа через Яндекс ID"
                            )
                        }
                    }
                }
        }
    }

}
