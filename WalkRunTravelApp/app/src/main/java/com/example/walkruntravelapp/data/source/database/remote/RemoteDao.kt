package com.example.walkruntravelapp.data.source.database.remote

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.Postgrest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteDao @Inject constructor(
    private val auth: Auth,
    private val postgrest: Postgrest
) {
    // Текущий UUID авторизованного пользователя (для RLS и запросов)
    fun getCurrentUserId(): String? = auth.currentUserOrNull()?.id

    // Вход по Email / паролю
    suspend fun signInWithEmail(userEmail: String, userPassword: String) {
        auth.signInWith(Email) {
            email = userEmail
            password = userPassword
        }
    }

    // Регистрация по Email / паролю
    suspend fun signUpWithEmail(userEmail: String, userPassword: String) {
        auth.signUpWith(Email) {
            email = userEmail
            password = userPassword
        }
    }

    suspend fun signOut() {
        auth.signOut()
    }

    // Доступ к конкретным таблицам (дальше добавим сюда типизированные DTO)
    fun routesTable() = postgrest.from("routes")
    fun profilesTable() = postgrest.from("profiles")
    fun planTable() = postgrest.from("plan")
    fun donePlanTable() = postgrest.from("doneplan")
    fun chatsTable() = postgrest.from("chats")
    fun movementTypesTable() = postgrest.from("movementtypes")
}
