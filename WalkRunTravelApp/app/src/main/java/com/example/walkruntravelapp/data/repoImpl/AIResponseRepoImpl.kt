package com.example.walkruntravelapp.data.repoImpl

import com.example.walkruntravelapp.data.di.safeApiCall
import com.example.walkruntravelapp.data.source.api.airesponse.AIResponseAPI
import com.example.walkruntravelapp.data.source.api.airesponse.entitites.ChatRequestDto
import com.example.walkruntravelapp.data.source.api.airesponse.entitites.MessageDto
import com.example.walkruntravelapp.data.source.api.airesponse.entitites.toDomain
import com.example.walkruntravelapp.data.source.database.local.LocalDao
import com.example.walkruntravelapp.data.source.database.local.entities.ChatEntity
import com.example.walkruntravelapp.data.source.database.remote.RemoteDao
import com.example.walkruntravelapp.domain.model.AIResponseModel
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject

/**
 * Реализация [AIResponseRepo].
 * Выполняет запросы к Supabase Edge Function ИИ-гида и сохраняет переписку в Room3.
 */
class AIResponseRepoImpl @Inject constructor(
    private val api: AIResponseAPI,
    private val localDao: LocalDao,
    private val remoteDao: RemoteDao
) : AIResponseRepo {

    private val systemMessage = MessageDto(
        role = "system",
        content = "Ты — дружелюбный гид-помощник приложения WalkRunTravel. " +
                "Отвечай на русском языке, кратко и по делу. Указывай только реально существующие достопримечательности. " +
                "Пиши обычным текстом без Markdown-символов (не используй **, * и #)."
    )

    private fun resolveUserId(): String {
        return remoteDao.getCurrentUserId() ?: "local_guest"
    }

    override fun observeChatHistory(): Flow<List<Pair<String, Boolean>>> {
        return localDao.getChatsByUser(resolveUserId()).map { entities ->
            entities.map { it.message to it.isUser }
        }
    }

    override suspend fun getResponse(msg: String): Result<AIResponseModel> {
        val userId = resolveUserId()

        // 1. Сохраняем сообщение пользователя в Room (isUser = true)
        localDao.insertChat(
            ChatEntity(
                userId = userId,
                isUser = true,
                message = msg,
                sentAt = Instant.now()
            )
        )

        // 2. Читаем весь контекст диалога из Room (ограничим последними 20 сообщениями, чтобы не переполнить контекст)
        val history = localDao.getChatsByUser(userId).first().takeLast(20)
        val requestDto = ChatRequestDto(
            messages = history.map { entity ->
                MessageDto(
                    role = if (entity.isUser) "user" else "assistant",
                    content = entity.message
                )
            }
        )

        // 3. Отправляем запрос в API и при успехе сохраняем ответ ИИ в Room (isUser = false)
        return safeApiCall {
            api.getRecommendation(requestDto)
        }.map { remoteModel ->
            val domainModel = remoteModel.toDomain()
            localDao.insertChat(
                ChatEntity(
                    userId = userId,
                    isUser = false,
                    message = domainModel.message,
                    sentAt = Instant.now()
                )
            )
            domainModel
        }
    }

    override suspend fun clearHistory() {
        localDao.clearChatsByUser(resolveUserId())
    }
}
