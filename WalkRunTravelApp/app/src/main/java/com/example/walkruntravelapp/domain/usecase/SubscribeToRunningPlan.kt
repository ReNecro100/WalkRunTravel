package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.UserDataModel

class SubscribeToRunningPlan {
    suspend operator fun invoke(user: UserDataModel) : UserDataModel {
        user.doesRunningPlan = !user.doesRunningPlan;
        return user;
    }
}