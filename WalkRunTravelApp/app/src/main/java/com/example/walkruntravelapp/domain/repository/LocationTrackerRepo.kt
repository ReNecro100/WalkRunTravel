package com.example.walkruntravelapp.domain.repository

import com.example.walkruntravelapp.domain.model.TheLocationModel

/**
 * Контракт провайдера текущих географических координат устройства.
 */
interface LocationTrackerRepo {
    suspend fun getCurrentLocation(): TheLocationModel?
}