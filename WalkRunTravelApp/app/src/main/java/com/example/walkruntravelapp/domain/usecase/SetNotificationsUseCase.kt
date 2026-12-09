package com.example.walkruntravelapp.domain.usecase.settings

import com.example.walkruntravelapp.domain.repository.SettingsRepo
import javax.inject.Inject

class SetNotificationsUseCase @Inject constructor(private val repo: SettingsRepo) {
    suspend operator fun invoke(enabled: Boolean) = repo.setNotificationsEnabled(enabled)
}
