package com.example.walkruntravelapp.data.source.maps

import android.content.Context
import android.location.Geocoder
import android.os.Build
import com.example.walkruntravelapp.data.source.maps.entities.MapRouteResult
import com.yandex.mapkit.RequestPoint
import com.yandex.mapkit.RequestPointType
import com.yandex.mapkit.directions.driving.DrivingOptions
import com.yandex.mapkit.directions.driving.DrivingRoute
import com.yandex.mapkit.directions.driving.DrivingRouter
import com.yandex.mapkit.directions.driving.DrivingSession
import com.yandex.mapkit.directions.driving.VehicleOptions
import com.yandex.mapkit.geometry.BoundingBox
import com.yandex.mapkit.geometry.Geometry
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.search.Address
import com.yandex.mapkit.search.Response
import com.yandex.mapkit.search.SearchManager
import com.yandex.mapkit.search.SearchOptions
import com.yandex.mapkit.search.SearchType
import com.yandex.mapkit.search.Session as SearchSession
import com.yandex.mapkit.search.ToponymObjectMetadata
import com.yandex.mapkit.transport.masstransit.FitnessOptions
import com.yandex.mapkit.transport.masstransit.PedestrianRouter
import com.yandex.mapkit.transport.masstransit.Route
import com.yandex.mapkit.transport.masstransit.RouteOptions
import com.yandex.mapkit.transport.masstransit.Session
import com.yandex.mapkit.transport.masstransit.TimeOptions
import com.yandex.runtime.Error
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.cos
import kotlin.math.sin

/**
 * Обёртка над Yandex MapKit SDK для расчёта дистанции, подбора целевых точек
 * и построения пешеходных, беговых и автомобильных маршрутов.
 */
@Singleton
class MapsAPI @Inject constructor(
    @ApplicationContext private val context: Context,
    private val pedestrianRouter: PedestrianRouter,
    private val drivingRouter: DrivingRouter,
    private val searchManager: SearchManager
) {

    suspend fun buildRoute(
        movementType: Int,
        waypoints: List<Point>,
        useWaypointsForAll: Boolean = false
    ): MapRouteResult = withContext(Dispatchers.Main) {
        require(waypoints.size >= 2) { "Для построения маршрута нужно минимум 2 точки" }

        val requestPoints = waypoints.mapIndexed { index, point ->
            val pointType = if (useWaypointsForAll || index == 0 || index == waypoints.lastIndex) {
                RequestPointType.WAYPOINT
            } else {
                RequestPointType.VIAPOINT
            }
            RequestPoint(point, pointType, null, null, null)
        }

        if (movementType == 3) {
            buildDrivingRoute(requestPoints)
        } else {
            buildPedestrianRoute(requestPoints, isRunning = (movementType == 2))
        }
    }

    private suspend fun buildPedestrianRoute(
        requestPoints: List<RequestPoint>,
        isRunning: Boolean
    ): MapRouteResult = suspendCancellableCoroutine { continuation ->
        val session = pedestrianRouter.requestRoutes(
            requestPoints,
            TimeOptions(),
            RouteOptions(FitnessOptions(false, false)),
            object : Session.RouteListener {
                override fun onMasstransitRoutes(routes: MutableList<Route>) {
                    val bestRoute = routes.firstOrNull()
                    if (bestRoute == null) {
                        continuation.resumeWithException(IllegalStateException("Маршрут не найден"))
                        return
                    }

                    val distance = bestRoute.metadata.weight.walkingDistance.value.toInt()
                    var duration = bestRoute.metadata.weight.time.value.toInt()
                    if (isRunning) {
                        duration /= 2
                    }

                    continuation.resume(
                        MapRouteResult(
                            points = bestRoute.geometry.points,
                            distanceMeters = distance,
                            durationSeconds = duration
                        )
                    )
                }

                override fun onMasstransitRoutesError(error: Error) {
                    continuation.resumeWithException(RuntimeException("Ошибка построения пешего маршрута: $error"))
                }
            }
        )

        continuation.invokeOnCancellation { session.cancel() }
    }

    private suspend fun buildDrivingRoute(
        requestPoints: List<RequestPoint>
    ): MapRouteResult = suspendCancellableCoroutine { continuation ->
        val session = drivingRouter.requestRoutes(
            requestPoints,
            DrivingOptions().apply { routesCount = 1 },
            VehicleOptions(),
            object : DrivingSession.DrivingRouteListener {
                override fun onDrivingRoutes(routes: MutableList<DrivingRoute>) {
                    val bestRoute = routes.firstOrNull()
                    if (bestRoute == null) {
                        continuation.resumeWithException(IllegalStateException("Автомобильный маршрут не найден"))
                        return
                    }

                    val distance = bestRoute.metadata.weight.distance.value.toInt()
                    val duration = bestRoute.metadata.weight.timeWithTraffic.value.toInt()

                    continuation.resume(
                        MapRouteResult(
                            points = bestRoute.geometry.points,
                            distanceMeters = distance,
                            durationSeconds = duration
                        )
                    )
                }

                override fun onDrivingRoutesError(error: Error) {
                    continuation.resumeWithException(RuntimeException("Ошибка построения автомаршрута: $error"))
                }
            }
        )

        continuation.invokeOnCancellation { session.cancel() }
    }

    /**
     * Ищет случайный реальный город / населённый пункт примерно на заданном расстоянии от старта.
     */
    suspend fun findRandomCityPoint(
        start: Point,
        targetDistanceMeters: Int
    ): Point = withContext(Dispatchers.Main) {
        // Если из UI пришло число < 1000 (например, 180 км вместо 180000 м), переводим в метры
        val effectiveDist = if (targetDistanceMeters in 1..999) {
            targetDistanceMeters * 1000.0
        } else {
            targetDistanceMeters.coerceAtLeast(10_000).toDouble()
        }

        // Делаем до 4 попыток в разных случайных направлениях
        repeat(4) {
            val angleRad = Math.toRadians((0..359).random().toDouble())
            // Берём случайную дистанцию от 60% до 100% от заданного радиуса
            val dist = effectiveDist * (0.6 + Math.random() * 0.4)

            val latOffset = (dist * cos(angleRad)) / 111_320.0
            val lonOffset = (dist * sin(angleRad)) / (111_320.0 * cos(Math.toRadians(start.latitude)))
            val probePoint = Point(start.latitude + latOffset, start.longitude + lonOffset)

            val cityCenter = findLocalityCenterNear(probePoint)
            if (cityCenter != null) {
                val actualDist = approxDistanceMeters(start, cityCenter)
                // Жёсткий фильтр: не ближе 5 км и не дальше targetDistance + 20%
                if (actualDist in 5_000.0..(effectiveDist * 1.2)) {
                    return@withContext cityCenter
                }
            }
        }

        // Фолбэк: точка строго на заданном расстоянии
        val fallbackAngle = Math.toRadians((0..359).random().toDouble())
        Point(
            start.latitude + (effectiveDist * 0.85 * cos(fallbackAngle)) / 111_320.0,
            start.longitude + (effectiveDist * 0.85 * sin(fallbackAngle)) / (111_320.0 * cos(Math.toRadians(start.latitude)))
        )
    }

    private suspend fun findLocalityCenterNear(probe: Point): Point? =
        suspendCancellableCoroutine { continuation ->
            val options = SearchOptions().apply {
                searchTypes = SearchType.GEO.value
                resultPageSize = 5
            }
            val session = searchManager.submit(
                probe,
                10, // зум уровня района/области, чтобы найти ближайший населённый пункт
                options,
                object : SearchSession.SearchListener {
                    override fun onSearchResponse(response: Response) {
                        val localityPoint = response.collection.children.firstNotNullOfOrNull { item ->
                            val obj = item.obj ?: return@firstNotNullOfOrNull null
                            val toponym = obj.metadataContainer.getItem(ToponymObjectMetadata::class.java)
                            val isLocality = toponym?.address?.components?.any {
                                it.kinds.contains(Address.Component.Kind.LOCALITY)
                            } ?: false

                            if (isLocality) obj.geometry.firstOrNull()?.point else null
                        }
                        continuation.resume(localityPoint)
                    }

                    override fun onSearchError(error: Error) {
                        continuation.resume(null)
                    }
                }
            )
            continuation.invokeOnCancellation { session.cancel() }
        }

    private fun approxDistanceMeters(p1: Point, p2: Point): Double {
        val dLat = (p2.latitude - p1.latitude) * 111_320.0
        val dLon = (p2.longitude - p1.longitude) * 111_320.0 * cos(Math.toRadians(p1.latitude))
        return kotlin.math.sqrt(dLat * dLat + dLon * dLon)
    }

    /**
     * Определяет название населённого пункта по координатам (MapKit Search + фолбэк Android Geocoder).
     */
    suspend fun reverseGeocodeCity(point: Point): String? {
        val mapKitName = withContext(Dispatchers.Main) {
            suspendCancellableCoroutine<String?> { continuation ->
                val options = SearchOptions().apply {
                    searchTypes = SearchType.GEO.value
                    resultPageSize = 10
                }
                val session = searchManager.submit(
                    point,
                    12, // зум ближе к населённому пункту, а не к федеральному округу
                    options,
                    object : SearchSession.SearchListener {
                        override fun onSearchResponse(response: Response) {
                            val items = response.collection.children.mapNotNull { it.obj }

                            // 1. Сначала ищем среди ВСЕХ результатов конкретный город/посёлок (LOCALITY)
                            for (obj in items) {
                                val toponym = obj.metadataContainer.getItem(ToponymObjectMetadata::class.java)
                                val components = toponym?.address?.components.orEmpty()

                                val locality = components.firstOrNull {
                                    it.kinds.contains(Address.Component.Kind.LOCALITY)
                                }?.name

                                if (!locality.isNullOrBlank()) {
                                    val region = components.firstOrNull {
                                        it.kinds.contains(Address.Component.Kind.PROVINCE) &&
                                                !it.name.contains("федеральный округ", ignoreCase = true)
                                    }?.name

                                    val fullName = listOfNotNull(locality, region)
                                        .distinct()
                                        .joinToString(", ")

                                    continuation.resume(fullName)
                                    return
                                }
                            }

                            // 2. Если ни одного LOCALITY не нашлось — берём район/область (без федерального округа)
                            for (obj in items) {
                                val toponym = obj.metadataContainer.getItem(ToponymObjectMetadata::class.java)
                                val components = toponym?.address?.components.orEmpty()
                                val areaOrRegion = components
                                    .filter {
                                        (it.kinds.contains(Address.Component.Kind.AREA) ||
                                                it.kinds.contains(Address.Component.Kind.PROVINCE)) &&
                                                !it.name.contains("федеральный округ", ignoreCase = true)
                                    }
                                    .map { it.name }
                                    .distinct()
                                    .joinToString(", ")

                                if (areaOrRegion.isNotBlank()) {
                                    continuation.resume(areaOrRegion)
                                    return
                                }
                            }

                            continuation.resume(null)
                        }

                        override fun onSearchError(error: Error) {
                            continuation.resume(null)
                        }
                    }
                )
                continuation.invokeOnCancellation { session.cancel() }
            }
        }

        if (!mapKitName.isNullOrBlank()) return mapKitName

        return withContext(Dispatchers.IO) {
            runCatching {
                val geocoder = Geocoder(context, Locale("ru", "RU"))
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(point.latitude, point.longitude, 1)
                val addr = addresses?.firstOrNull()
                listOfNotNull(
                    addr?.locality ?: addr?.subAdminArea,
                    addr?.adminArea
                ).distinct().joinToString(", ").ifBlank { null }
            }.getOrNull()
        }
    }


    fun estimateDistanceFromTime(
        totalTimeMinutes: Int,
        movementType: Int,
        pinsStayMinutes: Int = 0
    ): Int {
        val activeMoveMinutes = (totalTimeMinutes - pinsStayMinutes).coerceAtLeast(5)
        val metersPerMinute = when (movementType) {
            2 -> 165
            3 -> 650
            else -> 80
        }
        return activeMoveMinutes * metersPerMinute
    }
    fun generateLoopWaypoints(start: Point, targetDistanceMeters: Int): List<Point> {
// Треугольник из 4 точек (start -> p1 -> p2 -> start), чтобы не превышать лимит WAYPOINT MapKit
        val radiusMeters = (targetDistanceMeters / 5.2).coerceAtLeast(150.0)
        val baseAngle = (0..359).random().toDouble()
        fun offsetPoint(angleDeg: Double): Point {
            val rad = Math.toRadians(angleDeg)
            val dLat = (radiusMeters * cos(rad)) / 111_320.0
            val dLon = (radiusMeters * sin(rad)) / (111_320.0 * cos(Math.toRadians(start.latitude)))
            return Point(start.latitude + dLat, start.longitude + dLon)
        }
        val p1 = offsetPoint(baseAngle)
        val p2 = offsetPoint(baseAngle + 110.0)
        return listOf(start, p1, p2, start)
    }
    fun generateLinearWaypoints(start: Point, targetDistanceMeters: Int): List<Point> {
        val straightDistance = targetDistanceMeters * 0.75
        val angleRad = Math.toRadians((0..359).random().toDouble())
        val latOffset = (straightDistance * cos(angleRad)) / 111_320.0
        val lonOffset = (straightDistance * sin(angleRad)) / (111_320.0 * cos(Math.toRadians(start.latitude)))
        val midPoint = Point(start.latitude + latOffset * 0.5, start.longitude + lonOffset * 0.5)
        val endPoint = Point(start.latitude + latOffset, start.longitude + lonOffset)
        return listOf(start, midPoint, endPoint)
    }
}