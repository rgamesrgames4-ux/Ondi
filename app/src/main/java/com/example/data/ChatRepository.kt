package com.example.data

import com.example.data.local.ChatAccent
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.local.OndiDao
import com.example.data.local.OndiModel
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ChatRepository(private val dao: OndiDao) {

    val sessions: Flow<List<ChatSessionEntity>> = dao.observeSessions()

    fun observeMessages(sessionId: String): Flow<List<ChatMessageEntity>> =
        dao.observeMessages(sessionId)

    suspend fun getMessages(sessionId: String): List<ChatMessageEntity> =
        dao.getMessages(sessionId)

    suspend fun getSession(sessionId: String): ChatSessionEntity? =
        dao.getSession(sessionId)

    suspend fun createSession(
        initialTitle: String,
        model: OndiModel,
        accent: ChatAccent,
        hasImage: Boolean = false,
        isVoice: Boolean = false
    ): ChatSessionEntity {
        val now = System.currentTimeMillis()
        val session = ChatSessionEntity(
            id = UUID.randomUUID().toString(),
            title = initialTitle.ifBlank { "New chat" },
            modelId = model.id,
            accent = accent.name,
            hasImage = hasImage,
            isVoice = isVoice,
            previewText = "",
            createdAt = now,
            updatedAt = now
        )
        dao.upsertSession(session)
        return session
    }

    suspend fun saveMessage(
        sessionId: String,
        role: String,
        text: String,
        imageUri: String? = null,
        isError: Boolean = false
    ): ChatMessageEntity {
        val now = System.currentTimeMillis()
        val message = ChatMessageEntity(
            id = UUID.randomUUID().toString(),
            sessionId = sessionId,
            role = role,
            text = text,
            imageUri = imageUri,
            isError = isError,
            timestamp = now
        )
        dao.upsertMessage(message)
        dao.touchSession(
            sessionId = sessionId,
            preview = text.replace("\n", " ").take(90),
            updatedAt = now,
            hasImage = !imageUri.isNullOrBlank()
        )
        return message
    }

    suspend fun renameSession(sessionId: String, newTitle: String) {
        val clean = newTitle.trim().take(60)
        if (clean.isNotEmpty()) {
            dao.updateSessionTitle(sessionId, clean, System.currentTimeMillis())
        }
    }

    suspend fun setPinned(sessionId: String, isPinned: Boolean) {
        dao.updateSessionPinned(sessionId, isPinned)
    }

    suspend fun deleteSession(sessionId: String) {
        dao.deleteSession(sessionId)
    }

    suspend fun restoreSession(session: ChatSessionEntity, messages: List<ChatMessageEntity>) {
        dao.upsertSession(session)
        messages.forEach { dao.upsertMessage(it) }
    }
}
