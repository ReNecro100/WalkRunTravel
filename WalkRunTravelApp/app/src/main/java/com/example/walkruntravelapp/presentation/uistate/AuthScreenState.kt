package com.example.walkruntravelapp.presentation.ui.state

import com.example.walkruntravelapp.domain.model.UserDataModel

data class AuthScreenState(
    // Поля форм
    val login: String = "",
    val password: String = "",
    val name: String = "",
    val surname: String = "",
    val email: String = "",

    // Состояния экрана
    val isSignInMode: Boolean = false, // false = LoginPage, true = SignInPage
    val isLoading: Boolean = false,
    val errorMessage: String? = null,

    // Данные авторизованного пользователя (для перехода на Main и экрана профиля)
    val currentUser: UserDataModel? = null,

    val walksCount: Int = 0,
    val runsCount: Int = 0,
    val travelsCount: Int = 0,
    val notificationsEnabled: Boolean = true,
    val isCheckingSession: Boolean = false
)
