package com.example.walkruntravelapp.domain.usecase.auth

import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import javax.inject.Inject

class LogInUseCase @Inject constructor(private val repo: UserDataRepo) {
    suspend operator fun invoke(login: String, password: String): Result<UserDataModel> =
        repo.logIn(login, password)
}

class SignInUseCase @Inject constructor(private val repo: UserDataRepo) {
    suspend operator fun invoke(user: UserDataModel, password: String): Result<UserDataModel> =
        repo.signIn(user, password)
}

class LogInWithYandexUseCase @Inject constructor(private val repo: UserDataRepo) {
    suspend operator fun invoke(): Result<UserDataModel> =
        repo.signInWithYandex()
}

class RestoreSessionUseCase @Inject constructor(private val repo: UserDataRepo) {
    suspend operator fun invoke(): Result<UserDataModel?> =
        repo.restoreSession()
}

class LogOutUseCase @Inject constructor(private val repo: UserDataRepo) {
    suspend operator fun invoke(): Result<Unit> =
        repo.logOut()
}
