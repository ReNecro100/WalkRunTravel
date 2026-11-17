package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.UserDataModel

class UpdateRunningProgress {
    suspend operator fun invoke(user: UserDataModel) : UserDataModel{
        user.RunningProgress = user.RunningProgress + 1;
        return user
    }
}