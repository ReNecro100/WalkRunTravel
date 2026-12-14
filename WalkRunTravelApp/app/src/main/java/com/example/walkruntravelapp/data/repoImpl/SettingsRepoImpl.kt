package com.example.walkruntravelapp.data.repoImpl

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.walkruntravelapp.domain.repository.SettingsRepo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Реализация [SettingsRepo] на базе Jetpack Preferences DataStore.
 */
private val Context.dataStore by preferencesDataStore(name = "wrt_settings")

@Singleton
class SettingsRepoImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingsRepo {

    private val notificationsKey = booleanPreferencesKey("notifications_enabled")

    override fun observeNotificationsEnabled(): Flow<Boolean> {
        return context.dataStore.data.map { prefs ->
            prefs[notificationsKey] ?: true
        }
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[notificationsKey] = enabled
        }
    }
}
