package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.UserDataModel

/**
 * Контракт репозитория управления профилем пользователя, аутентификацией
 * (Email/пароль и OAuth Яндекс ID), сессиями и прогрессом плана пробежек.
 */
interface UserDataRepo {
    suspend fun logIn(login: String, password: String): Result<UserDataModel>
    suspend fun signIn(user: UserDataModel, password: String): Result<UserDataModel>
    suspend fun restoreSession(): Result<UserDataModel?>
    suspend fun logOut(): Result<Unit>
    suspend fun signInWithYandex(): Result<UserDataModel>
    suspend fun updateRunningPlanSubscription(userId: String, subscribed: Boolean): Result<Unit>
    suspend fun setRunningPlanSubscribed(userId: String, subscribed: Boolean): Result<Unit>
    suspend fun markPlanDayCompleted(userId: String, planId: Long): Result<Unit>

}