package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.RouteModel

interface RouteRepo {
    suspend fun getMap()
    suspend fun generateRoute(type: Int, distance: Int?, time: Int?): RouteModel
}