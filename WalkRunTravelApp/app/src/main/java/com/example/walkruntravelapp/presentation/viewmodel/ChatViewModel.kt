package com.example.walkruntravelapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.usecase.PlanTravel
import com.example.walkruntravelapp.domain.usecase.chat.ClearChatHistoryUseCase
import com.example.walkruntravelapp.domain.usecase.chat.ObserveChatHistoryUseCase
import com.example.walkruntravelapp.domain.usecase.chat.SendChatMessageUseCase
import com.example.walkruntravelapp.presentation.ui.state.ChatScreenState
import com.example.walkruntravelapp.presentation.ui.state.ChatUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel экрана чата с ИИ-гидом.
 * Управляет отправкой сообщений, отображением истории диалога и обсуждением маршрутов путешествий.
 */
@HiltViewModel
class ChatViewModel @Inject constructor(
    private val sendChatMessage: SendChatMessageUseCase,
    private val observeChatHistory: ObserveChatHistoryUseCase,
    private val clearChatHistory: ClearChatHistoryUseCase,
    private val planTravel: PlanTravel
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatScreenState())
    val uiState: StateFlow<ChatScreenState> = _uiState.asStateFlow()

    private var lastDiscussedRouteKey: String? = null

    init {
        viewModelScope.launch {
            observeChatHistory().collect { history ->
                _uiState.update { state ->
                    state.copy(
                        messages = history.map { (text, isUser) ->
                            ChatUiMessage(text = text, isUser = isUser)
                        }
                    )
                }
            }
        }
    }

    fun updateInputText(value: String) {
        _uiState.update { it.copy(inputText = value) }
    }

    fun sendMessage() {
        val text = _uiState.value.inputText.trim()
        if (text.isBlank() || _uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                inputText = "",
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            sendChatMessage(text)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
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

    fun startRouteDiscussion(route: RouteModel) {
        val routeKey = "${route.createdAt.time}_${route.distanceMeters}_${route.path?.lastOrNull()}"

        // Если этот же маршрут уже обсуждается или его история уже есть — не дублируем запрос
        if (routeKey == lastDiscussedRouteKey && _uiState.value.messages.isNotEmpty()) {
            return
        }

        lastDiscussedRouteKey = routeKey

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            clearChatHistory()
            planTravel(route)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                }
                .onFailure { error ->
                    lastDiscussedRouteKey = null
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
