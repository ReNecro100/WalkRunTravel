package com.example.walkruntravelapp.data.repoImpl

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import com.example.walkruntravelapp.data.di.safeApiCall
import com.example.walkruntravelapp.data.source.api.forecast.ForecastAPI
import com.example.walkruntravelapp.data.source.api.forecast.entities.toDomain
import com.example.walkruntravelapp.domain.model.ForecastModel
import com.example.walkruntravelapp.domain.model.TheLocationModel
import com.example.walkruntravelapp.domain.repository.ForecastRepo
import com.example.walkruntravelapp.domain.repository.LocationTrackerRepo
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDateTime
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds

class ForecastRepoImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: ForecastAPI,
    private val userDataRepo: UserDataRepo, // Чтобы узнать город пользователя
    // private val localDao: LocalDao // <-- Раскомментируй для Практики 16 (Room)
) : ForecastRepo, LocationTrackerRepo {

    override suspend fun getGeneralForecast(time: LocalDateTime): Result<ForecastModel> {
        val currentLocation = withTimeoutOrNull(7000L.milliseconds) {
            getCurrentLocation()
        } ?: return Result.failure(Exception("Не удалось получить геолокацию. Проверьте GPS и разрешения."))

        val networkResult = safeApiCall {
            api.getForecast(currentLocation?.latitude, currentLocation?.longitude)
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
    private val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): TheLocationModel? =
        suspendCancellableCoroutine { continuation ->
            // Проверяем, включён ли вообще GPS или определение по сети на телефоне
            val hasGps = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            val hasNetwork = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

            val provider = when {
                hasGps -> LocationManager.GPS_PROVIDER
                hasNetwork -> LocationManager.NETWORK_PROVIDER
                else -> {
                    continuation.resume(null)
                    return@suspendCancellableCoroutine
                }
            }

            val cancellationSignal = CancellationSignal()

            LocationManagerCompat.getCurrentLocation(
                locationManager,
                provider,
                cancellationSignal,
                ContextCompat.getMainExecutor(context)
            ) { location ->
                val result = location?.let {
                    TheLocationModel(
                        latitude = it.latitude,
                        longitude = it.longitude
                    )
                }
                if (continuation.isActive) {
                    continuation.resume(result)
                }
            }

            continuation.invokeOnCancellation {
                cancellationSignal.cancel()
            }
        }
}