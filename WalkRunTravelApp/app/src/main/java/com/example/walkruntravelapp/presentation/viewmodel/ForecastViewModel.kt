package com.example.walkruntravelapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walkruntravelapp.domain.model.AppError
import com.example.walkruntravelapp.domain.model.ForecastModel
import com.example.walkruntravelapp.domain.usecase.GetForecast
import com.example.walkruntravelapp.presentation.ui.state.ForecastScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

/**
 * ViewModel экрана прогноза погоды.
 * Загружает метеоданные по координатам стартовой точки и формирует рекомендации для активности.
 */
@HiltViewModel
class ForecastViewModel @Inject constructor(
    private val getForecast: GetForecast
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForecastScreenState())
    val uiState: StateFlow<ForecastScreenState> = _uiState.asStateFlow()

    private var lastLat: Double? = null
    private var lastLon: Double? = null

    fun loadForecast(
        time: LocalDateTime = LocalDateTime.now(),
        lat: Double? = lastLat,
        lon: Double? = lastLon
    ) {
        lastLat = lat
        lastLon = lon
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            getForecast(time, lat, lon)
                .onSuccess { model ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            forecast = model,
                            recommendationText = buildRecommendation(model)
                        )
                    }
                }
                .onFailure { error ->
                    val msg = (error as? AppError)?.userMessage ?: "Нет подключения к интернету. Не удалось загрузить погоду."
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: msg
                        )
                    }
                }
        }
    }

    private fun buildRecommendation(model: ForecastModel): String {
        val cond = model.condition.lowercase()
        return when {
            "дождь" in cond || "гроза" in cond || "снег" in cond ->
                "Ожидаются осадки — лучше выбрать короткий маршрут"
            model.windSpeed > 10.0 ->
                "Сильный ветер (${model.windSpeed} м/с), одевайтесь по погоде"
            model.temperature in 10.0..24.0 ->
                "Отличная погода для пробежки!"
            model.temperature < 0.0 ->
                "На улице морозно (${model.temperature}°), не забудьте разминку"
            else ->
                "Хорошее время для прогулки на свежем воздухе"
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
