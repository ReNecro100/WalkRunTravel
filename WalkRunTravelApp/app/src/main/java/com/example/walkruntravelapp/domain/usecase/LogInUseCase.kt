package com.example.walkruntravelapp.domain.usecase.auth

import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import javax.inject.Inject

/**
 * Сценарий использования для входа пользователя по логину (email) и паролю.
 */
class LogInUseCase @Inject constructor(private val repo: UserDataRepo) {
    suspend operator fun invoke(login: String, password: String): Result<UserDataModel> =
        repo.logIn(login, password)
}