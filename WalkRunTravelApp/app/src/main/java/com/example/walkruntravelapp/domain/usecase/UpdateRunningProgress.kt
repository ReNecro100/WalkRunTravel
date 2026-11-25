package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.UserDataModel
import javax.inject.Inject

class UpdateRunningProgress @Inject constructor() {
    suspend operator fun invoke(user: UserDataModel) : UserDataModel{
        user.runningProgress += 1;
        return user
    }
}