package com.example.walkruntravelapp.data.repoImpl

import com.example.walkruntravelapp.data.source.database.remote.RemoteDao
import com.example.walkruntravelapp.data.source.database.remote.entities.DonePlanDto
import com.example.walkruntravelapp.data.source.database.remote.entities.PlanDto
import com.example.walkruntravelapp.data.source.database.remote.entities.ProfileDto
import com.example.walkruntravelapp.data.source.database.remote.entities.toDomain
import com.example.walkruntravelapp.data.source.database.remote.entities.toProfileDto
import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import javax.inject.Inject

class UserDataRepoImpl @Inject constructor(
    private val remoteDao: RemoteDao
) : UserDataRepo {

    override suspend fun logIn(login: String, password: String): Result<UserDataModel> {
        return runCatching {
            // 1. Авторизуемся в Supabase Auth (login передаём как email)
            remoteDao.signInWithEmail(userEmail = login, userPassword = password)

            val userId = remoteDao.getCurrentUserId()
                ?: throw IllegalStateException("Не удалось получить ID пользователя после входа")

            // 2. Загружаем профиль из таблицы profiles
            val profileDto = remoteDao.profilesTable()
                .select {
                    filter {
                        eq("id", userId)
                    }
                }
                .decodeSingle<ProfileDto>()

            // 3. Считаем прогресс по беговому плану (doneplan / plan)
            val donePlans = remoteDao.donePlanTable()
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                }
                .decodeList<DonePlanDto>()

            val totalPlansCount = remoteDao.planTable()
                .select()
                .decodeList<PlanDto>()
                .size

            val doesRunningPlan = donePlans.isNotEmpty()
            val runningProgress = if (totalPlansCount > 0) {
                ((donePlans.size.toFloat() / totalPlansCount) * 100).toInt()
            } else {
                0
            }

            profileDto.toDomain(
                loginFallback = login,
                doesRunningPlan = doesRunningPlan,
                runningProgress = runningProgress
            )
        }
    }

    override suspend fun signIn(user: UserDataModel, password: String): Result<UserDataModel> {
        return runCatching {
            // 1. Регистрируем пользователя в Supabase Auth
            val newUserId = remoteDao.signUpWithEmail(
                userEmail = user.email,
                userPassword = password
            ) ?: throw IllegalStateException("Supabase Auth не вернул UUID пользователя")

            // 2. Вручную создаём запись в таблице profiles (так как триггера в БД нет)
            val profileDto = user.toProfileDto(generatedUuid = newUserId)
            remoteDao.profilesTable().insert(profileDto)

            // 3. Возвращаем актуальную доменную модель с новым UUID
            profileDto.toDomain(
                loginFallback = user.login,
                doesRunningPlan = false,
                runningProgress = 0
            )
        }
    }
}
