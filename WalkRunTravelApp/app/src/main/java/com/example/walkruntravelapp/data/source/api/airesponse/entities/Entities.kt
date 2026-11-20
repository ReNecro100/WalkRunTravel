package com.example.walkruntravelapp.data.source.api.airesponse.entities

import com.example.walkruntravelapp.domain.model.AIResponseModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AIResponseModelRemote(
    @SerialName("reply")
    val reply: String
)

fun AIResponseModelRemote.toDomain(): AIResponseModel = AIResponseModel(
    message = reply
)

@Serializable
data class ChatRequestDto(
    val messages: List<MessageDto>
)

@Serializable
data class MessageDto(
    val role: String,
    val content: String
)

/**
 * Превращает обычный текст пользователя в DTO запроса.
 */
fun String.toChatRequestDto(): ChatRequestDto = ChatRequestDto(
    messages = listOf(MessageDto("user", this))
)