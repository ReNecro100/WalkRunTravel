package com.example.walkruntravelapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.usecase.PlanTravel
import com.example.walkruntravelapp.presentation.ui.state.ChatScreenState
import com.example.walkruntravelapp.presentation.ui.state.ChatUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val aiResponseRepo: AIResponseRepo,
    private val planTravel: PlanTravel
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatScreenState())
    val uiState: StateFlow<ChatScreenState> = _uiState.asStateFlow()

    fun updateInputText(value: String) {
        _uiState.update { it.copy(inputText = value) }
    }

    fun sendMessage() {
        val text = _uiState.value.inputText.trim()
        if (text.isBlank()) return

        val userMsg = ChatUiMessage(text = text, isUser = true)
        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                inputText = "",
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            aiResponseRepo.getResponse(text)
                .onSuccess { aiResponse ->
                    val botMsg = ChatUiMessage(text = aiResponse.message, isUser = false)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            messages = it.messages + botMsg
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Ошибка связи с ИИ"
                        )
                    }
                }
        }
    }

    // Запуск обсуждения маршрута по нажатию «Обсудить» на главном экране
    fun startRouteDiscussion(route: RouteModel) {
        val introMsg = ChatUiMessage(
            text = "Обсудим мой маршрут (${route.pathType}, ${route.distanceMeters} м)",
            isUser = true
        )
        _uiState.update {
            it.copy(
                messages = it.messages + introMsg,
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            planTravel(route)
                .onSuccess { reply ->
                    val botMsg = ChatUiMessage(text = reply, isUser = false)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            messages = it.messages + botMsg
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Не удалось составить план поездки"
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
