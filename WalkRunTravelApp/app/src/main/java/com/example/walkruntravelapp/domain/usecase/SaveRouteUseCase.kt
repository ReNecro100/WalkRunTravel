package com.example.walkruntravelapp.domain.usecase.route

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.repository.RouteRepo
import javax.inject.Inject

class SaveRouteUseCase @Inject constructor(private val repo: RouteRepo) {
    suspend operator fun invoke(route: RouteModel) = repo.saveRoute(route)
}
