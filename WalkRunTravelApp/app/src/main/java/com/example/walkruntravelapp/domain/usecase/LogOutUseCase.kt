package com.example.walkruntravelapp.domain.usecase.auth

import com.example.walkruntravelapp.domain.repository.UserDataRepo
import javax.inject.Inject

/**
 * Сценарий использования для завершения текущей сессии пользователя и выхода из аккаунта.
 */
class LogOutUseCase @Inject constructor(private val repo: UserDataRepo) {
    suspend operator fun invoke(): Result<Unit> =
        repo.logOut()
}
