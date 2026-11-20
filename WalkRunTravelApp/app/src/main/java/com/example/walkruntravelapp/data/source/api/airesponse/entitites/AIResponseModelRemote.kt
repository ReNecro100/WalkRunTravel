package com.example.walkruntravelapp.data.source.api.airesponse.entitites

import com.example.walkruntravelapp.domain.model.AIResponseModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AIResponseModelRemote (
    @SerialName("reply")
    val reply: String
)

fun AIResponseModelRemote.toDomain() = AIResponseModel(
    message = reply
)



@Serializable
data class ChatRequestDto(
    val messages: List<MessageDto>
)

@Serializable
data class MessageDto(
    val role: String,    // "user", "assistant" или "system"
    val content: String  // Текст сообщения
)

fun String.toData() = ChatRequestDto(
    messages = listOf(MessageDto("user", this))
)