package com.example.walkruntravelapp.domain.model

sealed class AppError(val userMessage: String) : Exception(userMessage) {
    data object NoInternet : AppError("Нет подключения к интернету. Проверьте сеть и нажмите «Повторить».")
    data object Timeout : AppError("Сервер долго не отвечает. Попробуйте повторить запрос через пару секунд.")
    data object ServerError : AppError("Сервер временно недоступен (ошибка 5xx). Повторите попытку позже.")
    data object Unauthorized : AppError("Неверный логин или пароль, либо истекла сессия.")
    data object LocationUnavailable : AppError("Не удалось определить геопозицию. Проверьте, включён ли GPS.")
    data object RouteNotFound : AppError("Не удалось проложить маршрут в выбранной точке. Попробуйте изменить дистанцию или метки.")
    class Unknown(message: String? = null) : AppError(message ?: "Произошла непредвиденная ошибка. Попробуйте ещё раз.")
}
