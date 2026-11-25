package com.example.walkruntravelapp.presentation.ui.state

import com.example.walkruntravelapp.domain.model.ForecastModel

data class ForecastScreenState(
    val forecast: ForecastModel? = null,
    val recommendationText: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
