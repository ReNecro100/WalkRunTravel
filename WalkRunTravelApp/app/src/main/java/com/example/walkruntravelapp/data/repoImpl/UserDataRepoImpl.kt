package com.example.walkruntravelapp.data.repoImpl

import com.example.walkruntravelapp.data.source.api.yandex.YandexAuthManager
import com.example.walkruntravelapp.data.source.api.yandex.YandexIdAPI
import com.example.walkruntravelapp.data.source.database.local.LocalDao
import com.example.walkruntravelapp.data.source.database.local.entities.ProfileEntity
import com.example.walkruntravelapp.data.source.database.remote.RemoteDao
import com.example.walkruntravelapp.data.source.database.remote.entities.DonePlanDto
import com.example.walkruntravelapp.data.source.database.remote.entities.PlanDto
import com.example.walkruntravelapp.data.source.database.remote.entities.ProfileDto
import com.example.walkruntravelapp.data.source.database.remote.entities.toDomain
import com.example.walkruntravelapp.data.source.database.remote.entities.toProfileDto
import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import kotlinx.coroutines.flow.firstOrNull
import java.time.Instant
import java.util.Date
import java.util.UUID
import javax.inject.Inject

/**
 * Реализация [UserDataRepo].
 * Управляет аутентификацией через Supabase Auth и Yandex AuthSDK,
 * профилем пользователя в БД и прогрессом плана пробежек.
 */
class UserDataRepoImpl @Inject constructor(
    private val remoteDao: RemoteDao,
    private val localDao: LocalDao,
    private val yandexAuthManager: YandexAuthManager,
    private val yandexIdAPI: YandexIdAPI
) : UserDataRepo {

    override suspend fun logIn(login: String, password: String): Result<UserDataModel> {
        return runCatching {
            remoteDao.signInWithEmail(userEmail = login, userPassword = password)

            val userId = remoteDao.getCurrentUserId()
                ?: throw IllegalStateException("Не удалось получить ID пользователя после входа")

            loadUserProfile(userId = userId, loginFallback = login)
        }
    }

    override suspend fun signIn(user: UserDataModel, password: String): Result<UserDataModel> {
        return runCatching {
            val newUserId = remoteDao.signUpWithEmail(
                userEmail = user.email,
                userPassword = password
            ) ?: throw IllegalStateException("Supabase Auth не вернул UUID пользователя")

            val profileDto = user.toProfileDto(generatedUuid = newUserId)
            remoteDao.profilesTable().insert(profileDto)

            cacheProfileLocally(profileDto)

            profileDto.toDomain(
                loginFallback = user.login,
                doesRunningPlan = false,
                runningProgress = 0
            )
        }
    }

    override suspend fun restoreSession(): Result<UserDataModel?> {
        return runCatching {
            val userId = remoteDao.awaitSessionAndGetUserId() ?: return@runCatching null

            // Пробуем загрузить свежий профиль из Supabase; если нет интернета — берём из Room3
            runCatching {
                loadUserProfile(userId = userId, loginFallback = "")
            }.getOrElse {
                val cached = localDao.getProfile(userId).firstOrNull()
                    ?: throw it
                UserDataModel(
                    uuid = UUID.fromString(cached.id),
                    login = cached.email?.substringBefore("@") ?: cached.name.orEmpty(),
                    name = cached.name.orEmpty(),
                    surname = cached.surname.orEmpty(),
                    yandexId = cached.yandexId,
                    email = cached.email.orEmpty(),
                    doesRunningPlan = false,
                    runningProgress = 0,
                    createdAt = cached.createdAt?.let { Date.from(it) } ?: Date()
                )
            }
        }
    }

    override suspend fun logOut(): Result<Unit> {
        return runCatching {
            remoteDao.signOut()
        }
    }

    private suspend fun loadUserProfile(userId: String, loginFallback: String): UserDataModel {
        val profileDto = remoteDao.profilesTable()
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeSingle<ProfileDto>()

        cacheProfileLocally(profileDto)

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

        return profileDto.toDomain(
            loginFallback = loginFallback.ifBlank { profileDto.email?.substringBefore("@") ?: "fail"  },
            doesRunningPlan = doesRunningPlan,
            runningProgress = runningProgress
        )
    }

    private suspend fun cacheProfileLocally(dto: ProfileDto) {
        runCatching {
            localDao.upsertProfile(
                ProfileEntity(
                    id = dto.id,
                    name = dto.name,
                    surname = dto.surname,
                    yandexId = dto.yandexId,
                    email = dto.email,
                    createdAt = Instant.now()
                )
            )
        }
    }

    override suspend fun signInWithYandex(): Result<UserDataModel> {
        return runCatching {
            val yandexToken = yandexAuthManager.requestToken()
            val yandexUser = yandexIdAPI.getUserInfo("OAuth $yandexToken")

            val email = yandexUser.defaultEmail?.takeIf { it.isNotBlank() }
                ?: "${yandexUser.login ?: yandexUser.id}@yandex.ru"
            val techPassword = "Yandex_${yandexUser.id}_WrtSecure#2026"

            val userId = runCatching {
                remoteDao.signInWithEmail(userEmail = email, userPassword = techPassword)
                remoteDao.getCurrentUserId()
            }.getOrNull() ?: run {
                val createdId = remoteDao.signUpWithEmail(
                    userEmail = email,
                    userPassword = techPassword
                ) ?: throw IllegalStateException("Не удалось создать аккаунт Supabase через Яндекс")

                val profileDto = ProfileDto(
                    id = createdId,
                    name = yandexUser.firstName ?: yandexUser.login ?: "Пользователь",
                    surname = yandexUser.lastName ?: "",
                    yandexId = yandexUser.id,
                    email = email
                )
                remoteDao.profilesTable().insert(profileDto)
                createdId
            }

            runCatching {
                remoteDao.profilesTable().update(
                    { set("yandex_id", yandexUser.id) }
                ) {
                    filter { eq("id", userId) }
                }
            }

            loadUserProfile(
                userId = userId,
                loginFallback = yandexUser.login ?: email.substringBefore("@")
            )
        }
    }

    override suspend fun updateRunningPlanSubscription(
        userId: String,
        subscribed: Boolean
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun setRunningPlanSubscribed(userId: String, subscribed: Boolean): Result<Unit> {
        return runCatching {
            // Пробуем обновить в Supabase (если в таблице profiles есть колонка does_running_plan / is_subscribed)
            runCatching {
                remoteDao.profilesTable().update(
                    { set("does_running_plan", subscribed) }
                ) {
                    filter { eq("id", userId) }
                }
            }
        }
    }

    override suspend fun markPlanDayCompleted(userId: String, planId: Long): Result<Unit> {
        return runCatching {
            remoteDao.donePlanTable().insert(
                DonePlanDto(
                    userId = userId,
                    planId = planId
                )
            )
        }
    }

}
