package dev.hossain.hilight.core.database

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.hossain.hilight.core.model.ChatRole

@Entity(
    tableName = "chat_threads",
    indices = [
        Index(value = ["isPinned", "updatedAt"]),
    ],
)
data class ChatThreadEntity(
    @PrimaryKey val id: String,
    val title: String,
    val language: String?,
    val isPinned: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(
    tableName = "chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatThreadEntity::class,
            parentColumns = ["id"],
            childColumns = ["threadId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["threadId", "sequenceOrder"]),
    ],
)
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val threadId: String,
    val role: ChatRole,
    val content: String,
    val timestamp: Long,
    val sequenceOrder: Int,
)

/**
 * Projection row returned by [ChatDao.observeThreadSummaries] and [ChatDao.searchThreadSummaries].
 */
data class ChatThreadSummaryRow(
    @Embedded val thread: ChatThreadEntity,
    val messageCount: Int,
    val lastMessagePreview: String?,
)
