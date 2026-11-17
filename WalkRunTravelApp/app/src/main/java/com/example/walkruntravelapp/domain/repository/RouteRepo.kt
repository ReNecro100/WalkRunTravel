package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint

interface RouteRepo {
    suspend fun generateRoute(type: Int, distance: Int?, time: Int?, pins: List<RoutePoint>?): RouteModel

    suspend fun saveRoute(route: RouteModel)
}