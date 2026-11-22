package com.example.walkruntravelapp.domain.model

import java.util.Date
import java.util.UUID

data class UserDataModel(
    var uuid: UUID,
    var login: String,
    var name: String,
    var surname: String,
    var yandexId: String?,
    var email: String,
    var doesRunningPlan: Boolean,
    var runningProgress: Int,
    var createdAt: Date
)
