package com.example.walkruntravelapp.data.repoImpl

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.example.walkruntravelapp.data.source.database.remote.RemoteDao
import com.example.walkruntravelapp.data.source.database.remote.entities.RouteDto
import com.example.walkruntravelapp.data.source.maps.MapsAPI
import com.example.walkruntravelapp.data.source.maps.entities.toDomain
import com.example.walkruntravelapp.data.source.maps.entities.toYandexPoint
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.model.TheLocationModel
import com.example.walkruntravelapp.domain.repository.LocationTrackerRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo
import com.yandex.mapkit.geometry.Point
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import javax.inject.Inject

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
        pathType: String
    ): Result<RouteModel> = runCatching {
        val currentLoc = getCurrentLocation()
            ?: throw IllegalStateException("Не удалось определить текущую геопозицию")
        val startPoint = Point(currentLoc.latitude, currentLoc.longitude)

        val customPins = pins.orEmpty()
        val pinsStayMinutes = customPins.sumOf { it.duration ?: 0 }

        val targetDistance = when {
            distance != null && distance > 0 -> distance
            time != null && time > 0 -> mapsAPI.estimateDistanceFromTime(
                totalTimeMinutes = time,
                movementType = type,
                pinsStayMinutes = pinsStayMinutes
            )
            type == 3 -> 50_000
            else -> 1500
        }

        val isLoop = customPins.size >= 2 &&
                customPins.first().lat == customPins.last().lat &&
                customPins.first().lon == customPins.last().lon

        val waypoints = when {
            customPins.isNotEmpty() -> buildList {
                add(startPoint)
                addAll(customPins.map { it.toYandexPoint() })
            }
            type == 3 -> {
                val randomCity = mapsAPI.findRandomCityPoint(startPoint, targetDistance)
                listOf(startPoint, randomCity)
            }
            pathType == "Линия" -> mapsAPI.generateLinearWaypoints(startPoint, targetDistance)
            else -> mapsAPI.generateLoopWaypoints(startPoint, targetDistance)
        }

        val effectivePathType = when {
            customPins.isNotEmpty() -> if (isLoop) "Круг" else "Линия"
            type == 3 -> "Линия"
            else -> pathType
        }

        val mapResult = mapsAPI.buildRoute(
            movementType = type,
            waypoints = waypoints
        )

        mapResult.toDomain(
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
}
