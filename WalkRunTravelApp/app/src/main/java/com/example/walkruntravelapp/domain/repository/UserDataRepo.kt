package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.UserDataModel

interface UserDataRepo {
    suspend fun logIn(login: String, password: String): Result<UserDataModel>
    suspend fun signIn(user: UserDataRepo)
}