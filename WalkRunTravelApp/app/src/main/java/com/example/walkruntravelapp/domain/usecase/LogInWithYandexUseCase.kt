package com.example.walkruntravelapp.domain.usecase.auth

import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import javax.inject.Inject

class LogInWithYandexUseCase @Inject constructor(private val repo: UserDataRepo) {
    suspend operator fun invoke(): Result<UserDataModel> =
        repo.signInWithYandex()
}