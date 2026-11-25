package com.example.walkruntravelapp.presentation.ui.state

import com.example.walkruntravelapp.domain.model.UserDataModel

data class PlanDayItem(
    val dayNumber: Int,
    val distanceMeters: Int
)

data class PlanScreenState(
    val user: UserDataModel? = null,
    val currentLevel: Int = 1,
    val currentDay: Int = 1,
    val daysList: List<PlanDayItem> = listOf(
        PlanDayItem(1, 500),
        PlanDayItem(2, 750),
        PlanDayItem(3, 1000),
        PlanDayItem(4, 1250),
        PlanDayItem(5, 1500),
        PlanDayItem(6, 1750),
        PlanDayItem(7, 2000)
    ),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
