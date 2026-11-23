package com.example.walkruntravelapp.data.source.database.local.entities

import androidx.room3.ColumnTypeConverter
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant

@Serializable
data class RoutePointLocal(
    val latitude: Double,
    val longitude: Double
)

object TypeConverters {

    private val json = Json { ignoreUnknownKeys = true }

    @ColumnTypeConverter
    fun fromInstant(value: Instant?): Long? = value?.toEpochMilli()

    @ColumnTypeConverter
    fun toInstant(value: Long?): Instant? = value?.let { Instant.ofEpochMilli(it) }

    @ColumnTypeConverter
    fun fromRoutePoints(points: List<RoutePointLocal>?): String? =
        points?.let { json.encodeToString(it) }

    @ColumnTypeConverter
    fun toRoutePoints(raw: String?): List<RoutePointLocal>? =
        raw?.let { json.decodeFromString(it) }
}
