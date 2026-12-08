package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import javax.inject.Inject

class SubscribeToRunningPlan @Inject constructor(
    private val userDataRepo: UserDataRepo
) {
    suspend operator fun invoke(user: UserDataModel): UserDataModel {
        val newStatus = !user.doesRunningPlan
        userDataRepo.setRunningPlanSubscribed(user.uuid.toString(), newStatus)
        return user.copy(doesRunningPlan = newStatus)
    }
}
