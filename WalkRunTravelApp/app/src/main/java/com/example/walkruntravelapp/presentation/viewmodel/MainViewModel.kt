package com.example.walkruntravelapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.domain.usecase.CreateRoute
import com.example.walkruntravelapp.domain.usecase.route.GetCurrentLocationUseCase
import com.example.walkruntravelapp.domain.usecase.route.SaveRouteUseCase
import com.example.walkruntravelapp.presentation.ui.state.MainScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel главного экрана карты.
 * Управляет состоянием геолокации, стартовой точкой, промежуточными метками,
 * параметрами генерации маршрута и режимом активного трекинга.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val createRoute: CreateRoute,
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val saveRoute: SaveRouteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainScreenState())
    val uiState: StateFlow<MainScreenState> = _uiState.asStateFlow()

    fun loadCurrentLocation() {
        viewModelScope.launch {
            val location = getCurrentLocation()
            _uiState.update { state ->
                val defaultStart = state.customStartPoint ?: location?.let {
                    RoutePoint(lat = it.latitude, lon = it.longitude, name = "Старт", duration = 0)
                }
                state.copy(
                    currentLocation = location,
                    customStartPoint = defaultStart
                )
            }
        }
    }


    fun selectMovementType(type: Int) {
        _uiState.update { it.copy(selectedMovementType = type) }
    }

    fun selectRouteType(type: String) {
        _uiState.update { it.copy(routeType = type) }
    }

    fun updateTargetDistance(meters: Int?) {
        _uiState.update { it.copy(targetDistanceMeters = meters) }
    }

    fun updateTargetTime(minutes: Int?) {
        _uiState.update { it.copy(targetTimeMinutes = minutes) }
    }

    // Добавление метки тапом по карте
    fun addPin(lat: Double, lon: Double) {
        val newPin = RoutePoint(lat = lat, lon = lon, name = "Метка ${_uiState.value.pins.size + 1}", duration = 0)
        _uiState.update { it.copy(pins = it.pins + newPin) }
    }

    // Редактирование названия и длительности выбранной метки (экран SetupPin)
    fun updatePin(index: Int, name: String, durationMinutes: Int) {
        _uiState.update { state ->
            val updatedPins = state.pins.mapIndexed { i, pin ->
                if (i == index) pin.copy(name = name, duration = durationMinutes) else pin
            }
            state.copy(pins = updatedPins)
        }
    }

    // Удаление одной метки
    fun removePin(index: Int) {
        _uiState.update { state ->
            state.copy(pins = state.pins.filterIndexed { i, _ -> i != index })
        }
    }

    fun setCustomStartPoint(point: RoutePoint?) {
        _uiState.update { it.copy(customStartPoint = point) }
    }

    fun clearAllPins() {
        _uiState.update { state ->
            val gpsStart = state.currentLocation?.let {
                RoutePoint(lat = it.latitude, lon = it.longitude, name = "Старт", duration = 0)
            }
            state.copy(pins = emptyList(), customStartPoint = gpsStart)
        }
    }


    // Построение маршрута
    fun generateRoute() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            createRoute(
                type = state.selectedMovementType,
                distance = state.targetDistanceMeters,
                time = state.targetTimeMinutes,
                pins = state.pins.ifEmpty { null },
                pathType = state.routeType,
                customStart = state.customStartPoint
            ).onSuccess { route ->
                val finalRoute = route.copy(pathType = state.routeType)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentRoute = finalRoute
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Не удалось построить маршрут"
                    )
                }
            }
        }
    }
    // Кнопка GO (старт / завершение трекинга)
    fun toggleTracking() {
        val state = _uiState.value
        val route = state.currentRoute ?: return

        if (state.isTracking) {
            viewModelScope.launch {
                runCatching {
                    saveRoute(route)
                }.onFailure { error ->
                    android.util.Log.e("RouteSave", "Failed to save route", error)
                    _uiState.update {
                        it.copy(errorMessage = "Ошибка сохранения маршрута")
                    }
                }
                _uiState.update {
                    it.copy(
                        isTracking = false,
                        currentRoute = null
                    )
                }
            }
        } else {
            _uiState.update { it.copy(isTracking = true) }
        }
    }



    fun saveCurrentRoute() {
        val route = _uiState.value.currentRoute ?: return
        viewModelScope.launch {
            runCatching { saveRoute(route) }
        }
    }

    fun resetRoute() {
        _uiState.update { it.copy(currentRoute = null, isTracking = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
