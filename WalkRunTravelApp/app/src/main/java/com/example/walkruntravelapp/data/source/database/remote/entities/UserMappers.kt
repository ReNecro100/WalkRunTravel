package com.example.walkruntravelapp.data.source.database.remote.entities

import com.example.walkruntravelapp.domain.model.UserDataModel
import java.time.Instant
import java.util.Date
import java.util.UUID

fun ProfileDto.toDomain(
    loginFallback: String = "",
    doesRunningPlan: Boolean = false,
    runningProgress: Int = 0
): UserDataModel {
    val parsedDate = try {
        createdAt?.let { Date.from(Instant.parse(it)) } ?: Date()
    } catch (e: Exception) {
        Date()
    }

    return UserDataModel(
        uuid = UUID.fromString(id),
        login = loginFallback.ifBlank { email?.substringBefore("@").orEmpty() },
        name = name.orEmpty(),
        surname = surname.orEmpty(),
        yandexId = yandexId,
        email = email.orEmpty(),
        doesRunningPlan = doesRunningPlan,
        runningProgress = runningProgress,
        createdAt = parsedDate
    )
}

fun UserDataModel.toProfileDto(generatedUuid: String): ProfileDto {
    return ProfileDto(
        id = generatedUuid,
        name = name.ifBlank { null },
        surname = surname.ifBlank { null },
        yandexId = yandexId,
        email = email.ifBlank { null },
        createdAt = Instant.now().toString()
    )
}
