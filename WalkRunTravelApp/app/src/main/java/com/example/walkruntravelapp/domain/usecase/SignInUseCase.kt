package com.example.walkruntravelapp.domain.usecase.auth

import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import javax.inject.Inject

/**
 * Сценарий использования для регистрации нового аккаунта пользователя.
 */
class SignInUseCase @Inject constructor(private val repo: UserDataRepo) {
    suspend operator fun invoke(user: UserDataModel, password: String): Result<UserDataModel> =
        repo.signIn(user, password)
}