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

    // Регистрация по Email / паролю (возвращаем id нового пользователя)
    suspend fun signUpWithEmail(userEmail: String, userPassword: String): String? {
        val result = auth.signUpWith(Email) {
            email = userEmail
            password = userPassword
        }
        return result?.id ?: auth.currentUserOrNull()?.id
    }

    suspend fun signOut() {
        auth.signOut()
    }

    // Ожидаем восстановления сохранённой сессии из локального хранилища при старте приложения
    suspend fun awaitSessionAndGetUserId(): String? {
        auth.awaitInitialization()
        return auth.currentUserOrNull()?.id
    }


    // Доступ ко всем 7 таблицам по схеме БД
    fun profilesTable() = postgrest.from("profiles")
    fun routesTable() = postgrest.from("routes")
    fun planTable() = postgrest.from("plan")
    fun donePlanTable() = postgrest.from("doneplan")
    fun chatsTable() = postgrest.from("chats")
    fun movementTypesTable() = postgrest.from("movementtypes")
    fun routeTypesTable() = postgrest.from("routetypes")
}
