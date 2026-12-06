package com.example.walkruntravelapp.domain.usecase.settings

import com.example.walkruntravelapp.domain.repository.SettingsRepo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveNotificationsUseCase @Inject constructor(private val repo: SettingsRepo) {
    operator fun invoke(): Flow<Boolean> = repo.observeNotificationsEnabled()
}

class SetNotificationsUseCase @Inject constructor(private val repo: SettingsRepo) {
    suspend operator fun invoke(enabled: Boolean) = repo.setNotificationsEnabled(enabled)
}
