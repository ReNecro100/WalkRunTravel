package com.example.walkruntravelapp.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Контракт репозитория пользовательских настроек приложения (Preferences DataStore).
 */
interface SettingsRepo {
    fun observeNotificationsEnabled(): Flow<Boolean>
    suspend fun setNotificationsEnabled(enabled: Boolean)
}
