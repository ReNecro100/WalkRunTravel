package com.example.walkruntravelapp.domain.repository

interface UserDataRepo {
    suspend fun logIn(login: String, password: String): UserDataRepo
    suspend fun signIn(user: UserDataRepo)
}