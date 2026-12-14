package com.example.walkruntravelapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.usecase.SubscribeToRunningPlan
import com.example.walkruntravelapp.domain.usecase.UpdateRunningProgress
import com.example.walkruntravelapp.presentation.ui.state.PlanScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel экрана плана пробежек.
 * Вычисляет текущий уровень и день программы тренировок и управляет подпиской.
 */
@HiltViewModel
class PlanViewModel @Inject constructor(
    private val subscribeToRunningPlan: SubscribeToRunningPlan,
    private val updateRunningProgress: UpdateRunningProgress
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlanScreenState())
    val uiState: StateFlow<PlanScreenState> = _uiState.asStateFlow()

    fun setUser(user: UserDataModel) {
        val level = (user.runningProgress / 7) + 1
        val activeDay = (user.runningProgress % 7) + 1
        _uiState.update {
            it.copy(
                user = user,
                currentLevel = level,
                currentDay = activeDay
            )
        }
    }

    fun subscribeToPlan() {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                subscribeToRunningPlan(currentUser)
            }.onSuccess { updatedUser ->
                setUser(updatedUser)
                _uiState.update { it.copy(isLoading = false) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Ошибка подписки на план"
                    )
                }
            }
        }
    }

    fun completeCurrentDayWorkout() {
        val currentUser = _uiState.value.user ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                updateRunningProgress(currentUser)
            }.onSuccess { updatedUser ->
                setUser(updatedUser)
                _uiState.update { it.copy(isLoading = false) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Не удалось обновить прогресс"
                    )
                }
            }
        }
    }

    // Возвращает дистанцию текущего дня в метрах для запуска маршрута по кнопке GO
    fun getCurrentDayDistanceMeters(): Int {
        val state = _uiState.value
        return state.daysList.find { it.dayNumber == state.currentDay }?.distanceMeters ?: 500
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
