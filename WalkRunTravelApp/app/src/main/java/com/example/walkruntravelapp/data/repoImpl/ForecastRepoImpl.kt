package com.example.walkruntravelapp.data.repoImpl

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import com.example.walkruntravelapp.data.di.safeApiCall
import com.example.walkruntravelapp.data.di.toAppError
import com.example.walkruntravelapp.data.source.api.forecast.ForecastAPI
import com.example.walkruntravelapp.data.source.api.forecast.entities.toDomain
import com.example.walkruntravelapp.data.source.database.local.LocalDao
import com.example.walkruntravelapp.data.source.database.local.entities.ForecastEntity
import com.example.walkruntravelapp.domain.model.AppError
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

/**
 * Реализация [ForecastRepo] и [LocationTrackerRepo].
 * Обеспечивает загрузку прогноза погоды с offline-first кэшированием в локальной БД Room3.
 */
class ForecastRepoImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: ForecastAPI,
    private val userDataRepo: UserDataRepo, // Чтобы узнать город пользователя
    private val localDao: LocalDao // <-- Раскомментируй для Практики 16 (Room)
) : ForecastRepo, LocationTrackerRepo {

    override suspend fun getGeneralForecast(
        time: LocalDateTime,
        lat: Double?,
        lon: Double?
    ): Result<ForecastModel> {
        val targetLocation = if (lat != null && lon != null) {
            TheLocationModel(latitude = lat, longitude = lon)
        } else {
            withTimeoutOrNull(3000L.milliseconds) {
                getCurrentLocation()
            }
        }

        if (targetLocation == null) {
            val cached = localDao.getCachedForecast()
            if (cached != null) {
                return Result.success(cached.toDomain(time))
            }
            return Result.failure(
                IllegalStateException("Не удалось определить геопозицию. Включите GPS и повторите попытку.")
            )
        }

        val networkResult = safeApiCall {
            api.getForecast(targetLocation.latitude, targetLocation.longitude)
        }

        return if (networkResult.isSuccess) {
            val domainModel = networkResult.getOrThrow().toDomain(time)
            runCatching {
                localDao.upsertForecast(
                    ForecastEntity(
                        id = 1,
                        city = domainModel.city,
                        temperature = domainModel.temperature,
                        condition = domainModel.condition,
                        windSpeed = domainModel.windSpeed,
                        humidity = domainModel.humidity,
                        cachedAtEpoch = System.currentTimeMillis()
                    )
                )
            }
            Result.success(domainModel)
        } else {
            val cached = localDao.getCachedForecast()
            if (cached != null) {
                Result.success(cached.toDomain(time))
            } else {
                val error = networkResult.exceptionOrNull()?.toAppError() ?: AppError.NoInternet
                Result.failure(error)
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