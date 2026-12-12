package com.example.walkruntravelapp.presentation.ui.state

import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.model.TheLocationModel

data class MainScreenState(
    val currentLocation: TheLocationModel? = null,
    val selectedMovementType: Int = 1, // 1 - Прогулка, 2 - Пробежка, 3 - Поездка
    val routeType: String = "Круг", // "Круг" или "Линия"
    val targetDistanceMeters: Int? = null,
    val targetTimeMinutes: Int? = null,
    val pins: List<RoutePoint> = emptyList(),
    val currentRoute: RouteModel? = null,
    val isTracking: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val customStartPoint: RoutePoint? = null
)
