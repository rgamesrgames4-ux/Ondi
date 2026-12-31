package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class OndiModel(
    val id: String,
    val displayName: String,
    val badge: String,
    val subtitle: String
) {
    ONDI_BALANCED(
        id = "ondi_2_4",
        displayName = "Ondi 2.4",
        badge = "Balanced",
        subtitle = "Thoughtful everyday answers & reasoning"
    ),
    ONDI_FAST(
        id = "ondi_2_4_fast",
        displayName = "Ondi 2.4 Fast",
        badge = "Fast",
        subtitle = "Instant replies for quick thoughts"
    ),
    ONDI_VISION(
        id = "ondi_2_4_vision",
        displayName = "Ondi 2.4 Vision",
        badge = "Visual",
        subtitle = "Rich photo analysis & UI feedback"
    );

    companion object {
        fun fromId(id: String): OndiModel =
            entries.firstOrNull { it.id == id } ?: ONDI_BALANCED
    }
}

enum class ChatAccent {
    PEACH,
    MINT,
    CHARCOAL
}

@Entity(tableName = "chat_sessions")
data class ChatSessionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val modelId: String = OndiModel.ONDI_BALANCED.id,
    val accent: String = ChatAccent.PEACH.name,
    val isPinned: Boolean = false,
    val hasImage: Boolean = false,
    val isVoice: Boolean = false,
    val previewText: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val role: String, // "user" or "model"
    val text: String,
    val imageUri: String? = null,
    val isError: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
