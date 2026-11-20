package com.example.walkruntravelapp.data.source.api.forecast.entities

import com.example.walkruntravelapp.domain.model.ForecastModel
import com.example.walkruntravelapp.domain.model.HourlyForecast
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Serializable
data class HourlyForecastRemote(
    @SerialName("time")
    val timeStr: String,
    @SerialName("temp_c")
    val temperature: Double,
    @SerialName("condition")
    val condition: String
)

@Serializable
data class ForecastModelRemote(
    @SerialName("location")
    val city: String,
    @SerialName("condition")
    val condition: String,
    @SerialName("temp_c")
    val temperature: Double,
    @SerialName("humidity")
    val humidity: Double,
    @SerialName("wind_kph")
    val windSpeed: Double,
    @SerialName("forecast")
    val hourlyForecast: List<HourlyForecastRemote>
)

private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

fun HourlyForecastRemote.toDomain(): HourlyForecast = HourlyForecast(
    time = LocalDateTime.parse(timeStr, formatter),
    temperature = temperature,
    condition = condition
)

fun ForecastModelRemote.toDomain(currentTime: LocalDateTime): ForecastModel {
    val targetTime = currentTime.truncatedTo(ChronoUnit.HOURS)

    // Безопасно ищем индекс. Если не нашли (-1), берем 0
    val startIndex = hourlyForecast.indexOfFirst {
        it.timeStr.startsWith(targetTime.toString().substring(0, 13))
    }.takeIf { it != -1 } ?: 0

    // Берем максимум 4 элемента, но если их меньше (конец дня), берем сколько есть
    val relevantForecasts = hourlyForecast.drop(startIndex).take(4)

    if (relevantForecasts.isEmpty()) {
        return ForecastModel(
            city = city,
            time = currentTime,
            condition = condition,
            temperature = temperature,
            humidity = humidity,
            windSpeed = windSpeed,
            hourlyForecast = emptyList()
        )
    }

    val currentHour = relevantForecasts.first().toDomain()
    val futureHours = relevantForecasts.drop(1).map { it.toDomain() }

    return ForecastModel(
        city = city,
        time = currentHour.time,
        condition = currentHour.condition,
        temperature = currentHour.temperature,
        humidity = humidity,
        windSpeed = windSpeed,
        hourlyForecast = futureHours
    )
}