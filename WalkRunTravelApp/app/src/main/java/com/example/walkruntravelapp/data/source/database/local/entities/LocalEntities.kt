package com.example.walkruntravelapp.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.ColumnTypeConverters
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.walkruntravelapp.data.source.database.local.entities.TypeConverters
import java.time.Instant

@ColumnTypeConverters(TypeConverters::class)
@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,        // uuid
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
    val role: String,        // "user" / "assistant"
    val message: String,
    @ColumnInfo(name = "sent_at") val sentAt: Instant,
    val synced: Boolean = false   // ← offline-first: отправлено ли на сервер
)

@Entity(tableName = "plan")
data class PlanEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: Long,
    val day: Int,
    val distance: Double
)

@Entity(
    tableName = "doneplan",
    primaryKeys = ["user_id", "plan_id"]   // составной PK, как в Supabase
)
data class DonePlanEntity(
    @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "plan_id") val planId: Long,
    @ColumnInfo(name = "finished_at") val finishedAt: Long?   // epoch millis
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