package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint

interface RouteRepo {
    suspend fun generateRoute(type: Int, distance: Int?, time: Int?, pins: List<RoutePoint>?): Result<RouteModel>

    suspend fun saveRoute(route: RouteModel)
}