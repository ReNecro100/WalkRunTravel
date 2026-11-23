package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.TheLocationModel

interface LocationTracker {
    suspend fun getCurrentLocation(): TheLocationModel?
}