package com.example.walkruntravelapp.domain.usecase.route

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.TheLocationModel
import com.example.walkruntravelapp.domain.repository.LocationTrackerRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo
import javax.inject.Inject

class GetCurrentLocationUseCase @Inject constructor(private val repo: LocationTrackerRepo) {
    suspend operator fun invoke(): TheLocationModel? = repo.getCurrentLocation()
}

class SaveRouteUseCase @Inject constructor(private val repo: RouteRepo) {
    suspend operator fun invoke(route: RouteModel) = repo.saveRoute(route)
}
