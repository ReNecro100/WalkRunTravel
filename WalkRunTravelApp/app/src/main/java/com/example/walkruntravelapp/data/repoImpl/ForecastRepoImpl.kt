package com.example.walkruntravelapp.data.repository

import com.example.walkruntravelapp.data.di.safeApiCall
import com.example.walkruntravelapp.data.remote.safeApiCall
import com.example.walkruntravelapp.data.source.api.forecast.ForecastAPI
import com.example.walkruntravelapp.data.source.api.forecast.entities.ForecastAPI
import com.example.walkruntravelapp.data.source.api.forecast.entities.toDomain
import com.example.walkruntravelapp.domain.model.ForecastModel
import com.example.walkruntravelapp.domain.repository.ForecastRepo
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

class ForecastRepoImpl @Inject constructor(
    private val api: ForecastAPI,
    private val userDataRepo: UserDataRepo, // Чтобы узнать город пользователя
    // private val localDao: LocalDao // <-- Раскомментируй для Практики 16 (Room)
) : ForecastRepo {

    override suspend fun getGeneralForecast(time: LocalDateTime): Result<ForecastModel> {
        val networkResult = safeApiCall {
            api.getForecast(city)
        }
        return if (networkResult.isSuccess) {
            // Успех: мапим Remote -> Domain
            val remoteModel = networkResult.getOrNull()!!
            val domainModel = remoteModel.toDomain(time)

            // TODO Практика 16: Сохраняем в Room для офлайн-режима
            // localDao.upsertForecast(domainModel.toEntity(city))

            Result.success(domainModel)

        } else {
            // Ошибка сети: пробуем достать из локального кэша (Offline-first)
            // val cachedForecast = localDao.getForecast(city)
            // if (cachedForecast != null) {
            //     return Result.success(cachedForecast.toDomain(time))
            // }

            // Если и в кэше пусто, просто пробрасываем ошибку сети наверх (в UseCase -> ViewModel)
            networkResult.map { remote ->
                // Этот блок выполнится только при Success, при Failure ошибка пробросится автоматически
                remote.toDomain(time)
            }
        }
    }
}