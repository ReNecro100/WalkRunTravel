package com.example.walkruntravelapp.presentation.ui.state

data class ChatUiMessage(
    val text: String,
    val isUser: Boolean
)

data class ChatScreenState(
    val messages: List<ChatUiMessage> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
