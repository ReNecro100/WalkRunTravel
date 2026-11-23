package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.TheLocationModel

interface LocationTrackerRepo {
    suspend fun getCurrentLocation(): TheLocationModel?
}