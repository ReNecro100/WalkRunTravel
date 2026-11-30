package com.example.walkruntravelapp.data.source.maps

import com.example.walkruntravelapp.data.source.maps.entities.MapRouteResult
import com.yandex.mapkit.RequestPoint
import com.yandex.mapkit.RequestPointType
import com.yandex.mapkit.directions.driving.DrivingOptions
import com.yandex.mapkit.directions.driving.DrivingRoute
import com.yandex.mapkit.directions.driving.DrivingRouter
import com.yandex.mapkit.directions.driving.DrivingSession
import com.yandex.mapkit.directions.driving.VehicleOptions
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.transport.masstransit.PedestrianRouter
import com.yandex.mapkit.transport.masstransit.Route
import com.yandex.mapkit.transport.masstransit.RouteOptions
import com.yandex.mapkit.transport.masstransit.Session
import com.yandex.mapkit.transport.masstransit.TimeOptions
import com.yandex.runtime.Error
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.cos
import kotlin.math.sin
import com.yandex.mapkit.transport.masstransit.FitnessOptions

@Singleton
class MapsAPI @Inject constructor(
    private val pedestrianRouter: PedestrianRouter,
    private val drivingRouter: DrivingRouter
) {

    suspend fun buildRoute(
        movementType: Int,
        waypoints: List<Point>
    ): MapRouteResult = withContext(Dispatchers.Main) {
        require(waypoints.size >= 2) { "Для построения маршрута нужно минимум 2 точки" }

        val requestPoints = waypoints.mapIndexed { index, point ->
            val pointType = if (index == 0 || index == waypoints.lastIndex) {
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
            DrivingOptions(),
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
        // Для квадрата/круга из 4 точек периметр ≈ 4 * sqrt(2) * R ≈ 5.65 * R
        // С поправкой на реальные улицы (коэффициент 0.7) берём R = distance / 7.5
        val radiusMeters = (targetDistanceMeters / 7.5).coerceAtLeast(150.0)
        val latOffset = radiusMeters / 111_320.0
        val lonOffset = radiusMeters / (111_320.0 * cos(Math.toRadians(start.latitude)))

        // 4 точки по сторонам света (Север -> Восток -> Юг -> Запад -> возврат в Старт)
        val north = Point(start.latitude + latOffset, start.longitude)
        val east = Point(start.latitude, start.longitude + lonOffset)
        val south = Point(start.latitude - latOffset, start.longitude)
        val west = Point(start.latitude, start.longitude - lonOffset)

        return listOf(start, north, east, south, west, start)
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
