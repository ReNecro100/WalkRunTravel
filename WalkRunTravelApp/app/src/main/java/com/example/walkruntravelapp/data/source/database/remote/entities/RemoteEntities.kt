package com.example.walkruntravelapp.data.source.database.remote.entities

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// 1. Таблица: profiles (связана с auth.users.id)
@Serializable
data class ProfileDto(
    @SerialName("id")
    val id: String, // uuid из auth.users.id

    @SerialName("name")
    val name: String? = null,

    @SerialName("surname")
    val surname: String? = null,

    @SerialName("yandex_id")
    val yandexId: String? = null,

    @SerialName("email")
    val email: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null // timestamptz приходит строкой ISO-8601
)

// 2. Таблица: movementtypes
@Serializable
data class MovementTypeDto(
    @SerialName("id")
    val id: Short? = null, // int2

    @SerialName("name")
    val name: String
)

// 3. Таблица: routetypes
@Serializable
data class RouteTypeDto(
    @SerialName("id")
    val id: Short? = null, // int2

    @SerialName("name")
    val name: String
)

// 4. Таблица: routes
@Serializable
data class RouteDto(
    @SerialName("id")
    val id: Long? = null, // int8 (null при вставке новой записи)

    @SerialName("user_id")
    val userId: String, // uuid

    @SerialName("movement_type_id")
    val movementTypeId: Short? = null, // int2

    @SerialName("started_at")
    val startedAt: String? = null, // timestamptz

    @SerialName("duration_seconds")
    val durationSeconds: Int? = null, // int4

    @SerialName("distance")
    val distance: Float? = null, // float4

    @SerialName("path")
    val path: String? = null, // PostGIS geometry (обычно приходит в WKT/WKB или GeoJSON строкой)

    @SerialName("route_type")
    val routeType: Short? = null // int2
)

// 5. Таблица: plan
@Serializable
data class PlanDto(
    @SerialName("id")
    val id: Long? = null, // int8

    @SerialName("day")
    val day: Short, // int2

    @SerialName("distance")
    val distance: Float // float4
)

// 6. Таблица: doneplan (составной ключ user_id + plan_id)
@Serializable
data class DonePlanDto(
    @SerialName("user_id")
    val userId: String, // uuid

    @SerialName("plan_id")
    val planId: Long, // int8

    @SerialName("finished_at")
    val finishedAt: String? = null // timestamptz
)

// 7. Таблица: chats
@Serializable
data class ChatDto(
    @SerialName("id")
    val id: Long? = null, // int8

    @SerialName("user_id")
    val userId: String, // uuid

    @SerialName("message")
    val message: String? = null,

    @SerialName("sent_at")
    val sentAt: String? = null, // timestamptz

    @SerialName("is_user")
    val isUser: Boolean? = null // bool
)



@kotlinx.serialization.Serializable
data class RouteMovementTypeDto(
    @kotlinx.serialization.SerialName("movement_type_id")
    val movementTypeId: Short? = null
)
