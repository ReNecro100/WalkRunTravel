package com.example.walkruntravelapp.domain.usecase.route

import com.example.walkruntravelapp.domain.repository.RouteRepo
import javax.inject.Inject

class GetUserRouteStatsUseCase @Inject constructor(private val repo: RouteRepo) {
    suspend operator fun invoke(): Result<Triple<Int, Int, Int>> = repo.getUserRouteStats()
}
