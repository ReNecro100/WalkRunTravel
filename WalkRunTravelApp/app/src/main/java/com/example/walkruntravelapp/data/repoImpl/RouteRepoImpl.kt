package com.example.walkruntravelapp.data.repoImpl

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.example.walkruntravelapp.data.source.database.remote.RemoteDao
import com.example.walkruntravelapp.data.source.database.remote.entities.RouteDto
import com.example.walkruntravelapp.data.source.database.remote.entities.RouteMovementTypeDto
import com.example.walkruntravelapp.data.source.maps.MapsAPI
import com.example.walkruntravelapp.data.source.maps.entities.toDomain
import com.example.walkruntravelapp.data.source.maps.entities.toYandexPoint
import com.example.walkruntravelapp.domain.model.AppError
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.model.TheLocationModel
import com.example.walkruntravelapp.domain.repository.LocationTrackerRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo
import com.yandex.mapkit.geometry.Point
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.util.Locale
import javax.inject.Inject

/**
 * Реализация [RouteRepo] и [LocationTrackerRepo].
 * Отвечает за построение маршрутов через Yandex MapKit SDK, обратное геокодирование
 * и синхронизацию треков с таблицей `routes` в Supabase.
 */
class RouteRepoImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val mapsAPI: MapsAPI,
    private val remoteDao: RemoteDao
) : RouteRepo, LocationTrackerRepo {

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): TheLocationModel? {
        val hasFine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasCoarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) return null

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        val location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?: locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)

        return location?.let {
            TheLocationModel(latitude = it.latitude, longitude = it.longitude)
        }
    }

    override suspend fun generateRoute(
        type: Int,
        distance: Int?,
        time: Int?,
        pins: List<RoutePoint>?,
        pathType: String,

        customStart: RoutePoint?
    ): Result<RouteModel> = runCatching {
        val startPoint = if (customStart != null) {
            Point(customStart.lat, customStart.lon)
        } else {
            val currentLoc = getCurrentLocation() ?: throw AppError.LocationUnavailable
            Point(currentLoc.latitude, currentLoc.longitude)
        }


        val customPins = pins.orEmpty()
        val pinsStayMinutes = customPins.sumOf { it.duration ?: 0 }

        // Проверяем, не превышает ли суммарная длительность остановок на метках заданное время маршрута
        if (time != null && time > 0 && pinsStayMinutes >= time) {
            throw AppError.Unknown(
                "Невозможно построить маршрут: длительность пребывания на метках ($pinsStayMinutes мин) " +
                        "превышает или равна общему времени маршрута ($time мин)."
            )
        }

        val explicitTargetDistance = when {
            distance != null && distance > 0 -> distance
            time != null && time > 0 -> mapsAPI.estimateDistanceFromTime(
                totalTimeMinutes = time,
                movementType = type,
                pinsStayMinutes = pinsStayMinutes
            )
            else -> null
        }

        val effectivePathType = pathType

        // 1. Случай без пользовательских меток
        if (customPins.isEmpty()) {
            val targetDist = explicitTargetDistance ?: if (type == 3) 120_000 else 1500
            val waypoints = when {
                type == 3 && effectivePathType == "Круг" -> {
                    // Путешествие туда и обратно: ищем город на половине дистанции и возвращаемся в старт
                    val destinationCity = mapsAPI.findRandomCityPoint(startPoint, targetDist / 2)
                    listOf(startPoint, destinationCity, startPoint)
                }
                type == 3 -> {
                    // Линейное путешествие в одну сторону до целевого города
                    val destinationCity = mapsAPI.findRandomCityPoint(startPoint, targetDist)
                    listOf(startPoint, destinationCity)
                }
                effectivePathType == "Линия" -> mapsAPI.generateLinearWaypoints(startPoint, targetDist)
                else -> mapsAPI.generateLoopWaypoints(startPoint, targetDist)
            }
            val mapResult = mapsAPI.buildRoute(movementType = type, waypoints = waypoints)
            return@runCatching mapResult.toDomain(
                movementType = type,
                pathType = effectivePathType,
                customPins = emptyList()
            )
        }


        // 2. Случай с промежуточными метками (pins не пустой)
        val pinPoints = customPins.map { it.toYandexPoint() }
        val baseWaypoints = buildList {
            add(startPoint)
            addAll(pinPoints)
            if (effectivePathType == "Круг") {
                add(startPoint)
            }
        }

        val baseRoute = mapsAPI.buildRoute(
            movementType = type,
            waypoints = baseWaypoints,
            useWaypointsForAll = baseWaypoints.size <= 5
        )

        // Если задано время — проверяем, укладывается ли (время пути по дорогам + время на метках) в целевое время
        if (time != null && time > 0) {
            val totalTimeMinutes = (baseRoute.durationSeconds / 60) + pinsStayMinutes
            if (totalTimeMinutes > time * 1.15) {
                throw AppError.Unknown(
                    "Невозможно уложиться в $time мин: дорога ($totalTimeMinutes мин с учётом остановок на метках) занимает больше времени."
                )
            }
        }

        // Если длина/время не заданы — просто возвращаем маршрут через указанные метки
        if (explicitTargetDistance == null) {
            return@runCatching baseRoute.toDomain(
                movementType = type,
                pathType = effectivePathType,
                customPins = customPins
            )
        }

        // Если путь только через метки уже длиннее заданного лимита (> +15%) — построить невозможно
        if (baseRoute.distanceMeters > explicitTargetDistance * 1.15) {
            throw AppError.Unknown(
                "Невозможно построить маршрут на ${String.format(Locale.US, "%.1f", explicitTargetDistance / 1000.0)} км: " +
                        "путь через выбранные метки уже занимает ${String.format(Locale.US, "%.1f", baseRoute.distanceMeters / 1000.0)} км."
            )
        }

        // Если путь через метки укладывается в погрешность (±15%) — сразу отдаём его
        if (baseRoute.distanceMeters >= explicitTargetDistance * 0.85) {
            return@runCatching baseRoute.toDomain(
                movementType = type,
                pathType = effectivePathType,
                customPins = customPins
            )
        }

        // Иначе: метки пройдены по пути, но нужно добрать недостающую дистанцию!
        val missingMeters = (explicitTargetDistance - baseRoute.distanceMeters).coerceAtLeast(300)
        val lastPin = pinPoints.last()

        val extendedWaypoints = buildList {
            add(startPoint)
            addAll(pinPoints)
            if (effectivePathType == "Линия") {
                val tail = mapsAPI.generateLinearWaypoints(lastPin, missingMeters).drop(1)
                addAll(tail)
            } else {
                val detour = mapsAPI.generateLoopWaypoints(lastPin, missingMeters).drop(1).dropLast(1)
                addAll(detour)
                add(startPoint)
            }
        }

        val finalRoute = mapsAPI.buildRoute(
            movementType = type,
            waypoints = extendedWaypoints,
            useWaypointsForAll = false
        )

        finalRoute.toDomain(
            movementType = type,
            pathType = effectivePathType,
            customPins = customPins
        )
    }

    override suspend fun getPlaceName(lat: Double, lon: Double): String? {
        return mapsAPI.reverseGeocodeCity(Point(lat, lon))
    }


    override suspend fun saveRoute(route: RouteModel) {
        val userId = remoteDao.getCurrentUserId()
            ?: throw IllegalStateException("Пользователь не авторизован")

        val lineStringWkt = route.path
            ?.takeIf { it.size >= 2 }
            ?.joinToString(
                prefix = "SRID=4326;LINESTRING(",
                postfix = ")",
                separator = ", "
            ) { "${it.lon} ${it.lat}" }

        val routeDto = RouteDto(
            id = System.currentTimeMillis(),
            userId = userId,
            movementTypeId = route.movementType.toShort(),
            startedAt = Instant.ofEpochMilli(route.createdAt.time).toString(),
            durationSeconds = route.durationSeconds,
            distance = route.distanceMeters.toFloat(),
            path = lineStringWkt,
            routeType = if (route.pathType == "Линия") 2 else 1
        )

        remoteDao.routesTable().insert(routeDto)
    }
    override suspend fun getUserRouteStats(): Result<Triple<Int, Int, Int>> = runCatching {
        val userId = remoteDao.getCurrentUserId()
            ?: return@runCatching Triple(0, 0, 0)

        val routes = remoteDao.routesTable()
            .select(io.github.jan.supabase.postgrest.query.Columns.list("movement_type_id")) {
                filter {
                    eq("user_id", userId)
                }
            }
            .decodeList<RouteMovementTypeDto>()

        val walks = routes.count { it.movementTypeId?.toInt() == 1 }
        val runs = routes.count { it.movementTypeId?.toInt() == 2 }
        val travels = routes.count { it.movementTypeId?.toInt() == 3 }

        Triple(walks, runs, travels)
    }


}
