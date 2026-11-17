package com.example.walkruntravelapp.domain.usecase

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo
import java.util.Date
import javax.inject.Inject

class CreateRoute @Inject constructor(
    private val routeRepo: RouteRepo,
) {
    suspend operator fun invoke(type: Int, distance: Int?, time: Int?, pins: List<RoutePoint>?) : RouteModel{
        var loss = Int.MAX_VALUE;
        var routeToReturn = RouteModel(Date(0),0,0,0,listOf<RoutePoint>());
        repeat(5){
            var newRoute = routeRepo.generateRoute(type, distance, time, pins);
            if (newRoute.path===null){
                return@repeat
            }
            if (distance != null){
                var distance_MSE_loss = MSE(distance!!, newRoute.distance_meters)
                if (distance_MSE_loss<loss){
                    loss = distance_MSE_loss
                    routeToReturn = newRoute
                }
            }
            if (time != null){
                var duration_MSE_loss = MSE(time!!, newRoute.duration_seconds)
                if (duration_MSE_loss<loss){
                    loss = duration_MSE_loss
                    routeToReturn = newRoute
                }
            }
        }
        routeRepo.saveRoute(routeToReturn)
        return routeToReturn;
    }
    fun MSE(y_actual: Int, y_pred: Int): Int{
        return (y_actual-y_pred)*(y_actual-y_pred);
    }
}