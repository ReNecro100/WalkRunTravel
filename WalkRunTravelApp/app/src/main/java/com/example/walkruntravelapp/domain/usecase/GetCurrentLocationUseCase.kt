package com.example.walkruntravelapp.domain.usecase.route

import com.example.walkruntravelapp.domain.model.TheLocationModel
import com.example.walkruntravelapp.domain.repository.LocationTrackerRepo
import javax.inject.Inject

class GetCurrentLocationUseCase @Inject constructor(private val repo: LocationTrackerRepo) {
    suspend operator fun invoke(): TheLocationModel? = repo.getCurrentLocation()
}