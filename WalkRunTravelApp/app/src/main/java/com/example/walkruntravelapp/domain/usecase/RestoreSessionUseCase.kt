package com.example.walkruntravelapp.domain.usecase.auth

import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import javax.inject.Inject

/**
 * Сценарий использования для проверки и восстановления активной сессии при запуске приложения.
 */
class RestoreSessionUseCase @Inject constructor(private val repo: UserDataRepo) {
    suspend operator fun invoke(): Result<UserDataModel?> =
        repo.restoreSession()
}