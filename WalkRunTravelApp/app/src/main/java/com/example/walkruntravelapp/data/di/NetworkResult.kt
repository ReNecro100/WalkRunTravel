package com.example.walkruntravelapp.data.di

import com.example.walkruntravelapp.domain.model.AppError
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

private fun String.containsSensitiveTechInfo(): Boolean =
    contains("http://", ignoreCase = true) ||
            contains("https://", ignoreCase = true) ||
            contains("apikey", ignoreCase = true) ||
            contains("Bearer ", ignoreCase = true) ||
            contains("supabase", ignoreCase = true) ||
            contains("Exception", ignoreCase = true)

fun Throwable.toAppError(): AppError {
    val rawMessage = message.orEmpty()

    // Если это наш безопасный бизнес-текст (без технических URL, ключей и стектрейсов) — пропускаем как есть
    if (this is AppError && !rawMessage.containsSensitiveTechInfo()) {
        return AppError.Unknown()
    }

    return when (this) {
        is java.net.UnknownHostException,
        is java.net.ConnectException -> AppError.NoInternet

        is java.net.SocketTimeoutException,
        is kotlinx.coroutines.TimeoutCancellationException -> AppError.Timeout

        is retrofit2.HttpException -> when (code()) {
            401, 403 -> AppError.Unauthorized
            in 500..599 -> AppError.ServerError
            else -> AppError.Unknown("Ошибка сервера (${code()}). Попробуйте повторить.")
        }

        else -> when {
            rawMessage.contains("Unable to resolve host", ignoreCase = true) ||
                    rawMessage.contains("Failed to connect", ignoreCase = true) ||
                    rawMessage.contains("No address associated", ignoreCase = true) -> AppError.NoInternet

            rawMessage.contains("timeout", ignoreCase = true) -> AppError.Timeout

            rawMessage.contains("Invalid login credentials", ignoreCase = true) ||
                    rawMessage.contains("Unauthorized", ignoreCase = true) ||
                    rawMessage.contains("401") -> AppError.Unauthorized

            rawMessage.contains("User already registered", ignoreCase = true) ->
                AppError.Unknown("Пользователь с таким email уже зарегистрирован.")

            rawMessage.contains("Маршрут не найден", ignoreCase = true) ||
                    rawMessage.contains("NetworkErrorBinding", ignoreCase = true) -> AppError.RouteNotFound

            rawMessage.contains("526") ||
                    rawMessage.contains("502") ||
                    rawMessage.contains("503") ||
                    rawMessage.contains("504") ||
                    rawMessage.contains("ssl", ignoreCase = true) ||
                    rawMessage.contains("certificate", ignoreCase = true) -> AppError.ServerError

            else -> AppError.Unknown()
        }
    }
}
