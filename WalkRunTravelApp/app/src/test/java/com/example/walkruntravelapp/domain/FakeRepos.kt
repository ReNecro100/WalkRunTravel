package com.example.walkruntravelapp.domain

import com.example.walkruntravelapp.domain.model.AIResponseModel
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo
import javax.inject.Inject

class FakeRouteRepo (
    private val routesToReturn: List<RouteModel>
) : RouteRepo {
    private var callCount = 0
    override suspend fun generateRoute(type: Int, distance: Int?, time: Int?): RouteModel {
        val route = routesToReturn[callCount % routesToReturn.size]
        callCount++
        return route
    }
}

class FakeAIResponseRepo() : AIResponseRepo {
    override suspend fun getResponse(msg: String): AIResponseModel {
        return AIResponseModel(msg)
    }
}