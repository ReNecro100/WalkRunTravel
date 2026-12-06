package com.example.walkruntravelapp.data.source.database.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.ColumnTypeConverters
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import java.time.Instant

@ColumnTypeConverters(TypeConverters::class)
@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    val name: String?,
    val surname: String?,
    @ColumnInfo(name = "yandex_id") val yandexId: String?,
    val email: String?,
    @ColumnInfo(name = "created_at") val createdAt: Instant?
)

@ColumnTypeConverters(TypeConverters::class)
@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long = 0,
    @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "is_user") val isUser: Boolean,
    val message: String,
    @ColumnInfo(name = "sent_at") val sentAt: Instant
)

@Entity(tableName = "forecast_cache")
data class ForecastEntity(
    @PrimaryKey val id: Int = 1, // храним последний актуальный прогноз
    val city: String,
    val temperature: Double,
    val condition: String,
    @ColumnInfo(name = "wind_speed") val windSpeed: Double,
    val humidity: Double,
    @ColumnInfo(name = "cached_at_epoch") val cachedAtEpoch: Long
)

@Entity(tableName = "plan")
data class PlanEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: Long,
    val day: Int,
    val distance: Float
)

@ColumnTypeConverters(TypeConverters::class)
@Entity(
    tableName = "doneplan",
    primaryKeys = ["user_id", "plan_id"]
)
data class DonePlanEntity(
    @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "plan_id") val planId: Long,
    @ColumnInfo(name = "finished_at") val finishedAt: Instant?
)

@Entity(tableName = "movementtypes")
data class MovementTypeEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: Int,
    val name: String
)

@Entity(tableName = "routetypes")
data class RouteTypeEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: Int,
    val name: String
)

@ColumnTypeConverters(TypeConverters::class)
@Entity(tableName = "routes")
data class RouteEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "local_id") val localId: Long = 0,
    @ColumnInfo(name = "remote_id") val remoteId: Long? = null,
    @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "movement_type_id") val movementTypeId: Int?,
    @ColumnInfo(name = "started_at") val startedAt: Instant?,
    @ColumnInfo(name = "duration_seconds") val durationSeconds: Int?,
    val distance: Float?,
    val path: List<RoutePointLocal>,
    @ColumnInfo(name = "route_type") val routeType: Int?
)
