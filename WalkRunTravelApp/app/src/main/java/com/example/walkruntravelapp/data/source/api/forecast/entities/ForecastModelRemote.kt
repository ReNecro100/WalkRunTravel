package com.example.walkruntravelapp.data.source.api.forecast.entities
import com.example.walkruntravelapp.data.source.database.local.entities.ForecastEntity
import com.example.walkruntravelapp.domain.model.ForecastModel
import com.example.walkruntravelapp.domain.model.HourlyForecast
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
// Формат, который обычно присылает WeatherAPI
private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
@Serializable
data class ForecastModelRemote (
    @SerialName("location")
    var city: String,
    @SerialName("condition")
    var condition: String,
    @SerialName("temp_c")
    var temperature: Double,
    @SerialName("humidity")
    var humidity: Double,
    @SerialName("wind_kph")
    var windSpeed: Double,
    @SerialName("forecast")
    val hourlyForecast: List<HourlyForecastRemote>
)
fun ForecastModelRemote.toDomain(currentTime: LocalDateTime): ForecastModel {
    val targetTime = currentTime.truncatedTo(ChronoUnit.HOURS)

    val startIndex = hourlyForecast.indexOfFirst { LocalDateTime.parse(it.time, formatter) == targetTime }
        .takeIf { it != -1 } ?: 0

    val maxItemsToTake = 4

    val relevantForecasts = hourlyForecast.drop(startIndex).take(maxItemsToTake)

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
        condition = currentHour.condition, // Логичнее брать условие текущего часа
        temperature = currentHour.temperature,
        humidity = humidity, // Или currentHour.humidity, если оно есть в часовом прогнозе
        windSpeed = windSpeed,
        hourlyForecast = futureHours // Вот здесь будет ровно столько элементов, сколько осталось до конца прогноза
    )
}
@Serializable
data class HourlyForecastRemote(
    @SerialName("time") // Вот тут мне надо
    val time: String, // "15:00"
    @SerialName("temp_c") // Вот тут мне надо
    val temperature: Double,
    @SerialName("condition") // Вот тут мне надо
    val condition: String
)

fun HourlyForecastRemote.toDomain() = HourlyForecast(
    time = LocalDateTime.parse(time, formatter),
    temperature = temperature,
    condition = condition
)

fun ForecastEntity.toDomain(time: LocalDateTime) = ForecastModel(time = time, temperature = temperature, condition = "${condition} (офлайн-кэш)", windSpeed = windSpeed, humidity = humidity, city = city, hourlyForecast = emptyList())