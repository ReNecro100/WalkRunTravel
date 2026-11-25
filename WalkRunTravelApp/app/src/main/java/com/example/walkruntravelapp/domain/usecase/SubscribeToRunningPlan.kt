package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.UserDataModel
import javax.inject.Inject

class SubscribeToRunningPlan @Inject constructor() {
    suspend operator fun invoke(user: UserDataModel) : UserDataModel {
        user.doesRunningPlan = !user.doesRunningPlan;
        return user;
    }
}