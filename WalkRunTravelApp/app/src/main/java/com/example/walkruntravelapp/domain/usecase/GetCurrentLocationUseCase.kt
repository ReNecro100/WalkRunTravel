package com.example.walkruntravelapp.domain.usecase.route

import com.example.walkruntravelapp.domain.model.TheLocationModel
import com.example.walkruntravelapp.domain.repository.LocationTrackerRepo
import javax.inject.Inject

/**
 * Сценарий использования для получения текущих географических координат устройства.
 */
class GetCurrentLocationUseCase @Inject constructor(private val repo: LocationTrackerRepo) {
    suspend operator fun invoke(): TheLocationModel? = repo.getCurrentLocation()
}