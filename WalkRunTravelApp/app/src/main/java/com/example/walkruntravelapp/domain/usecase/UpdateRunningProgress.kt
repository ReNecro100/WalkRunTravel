package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import javax.inject.Inject

/**
 * Сценарий использования для фиксации пройденного дня плана тренировок.
 */
class UpdateRunningProgress @Inject constructor(
    private val userDataRepo: UserDataRepo
) {
    suspend operator fun invoke(user: UserDataModel): UserDataModel {
        val completedPlanId = (user.runningProgress + 1).toLong()
        userDataRepo.markPlanDayCompleted(user.uuid.toString(), completedPlanId)
        return user.copy(runningProgress = user.runningProgress + 1)
    }
}
