package com.example.walkruntravelapp.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepo {
    fun observeNotificationsEnabled(): Flow<Boolean>
    suspend fun setNotificationsEnabled(enabled: Boolean)
}
