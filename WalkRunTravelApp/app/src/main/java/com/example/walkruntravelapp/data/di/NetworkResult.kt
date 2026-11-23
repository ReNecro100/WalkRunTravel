package com.example.walkruntravelapp.data.di

import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

// 1. Наши кастомные типы ошибок (sealed class)
sealed class DomainError(message: String) : Exception(message) {
    object NetworkError : DomainError("Нет подключения к сети")
    object TimeoutError : DomainError("Превышено время ожидания ответа")
    data class HttpError(val code: Int) : DomainError("Ошибка сервера: код $code")
    object UnknownError : DomainError("Неизвестная ошибка при выполнении запроса")
}

// 2. Сама функция-обёртка
suspend fun <T> safeApiCall(call: suspend () -> Response<T>): Result<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            // Если HTTP 2xx и тело не пустое -> успех
            response.body()?.let { Result.success(it) }
                ?: Result.failure(DomainError.UnknownError)
        } else {
            // Если HTTP 4xx или 5xx -> ошибка с кодом
            Result.failure(DomainError.HttpError(response.code()))
        }
    } catch (e: SocketTimeoutException) {
        Result.failure(DomainError.TimeoutError)
    } catch (e: UnknownHostException) {
        Result.failure(DomainError.NetworkError)
    } catch (e: IOException) {
        Result.failure(DomainError.NetworkError)
    } catch (e: Exception) {
        // Любой другой краш (например, ошибка парсинга JSON)
        Result.failure(DomainError.UnknownError)
    }
}