package dev.hossain.hilight.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for persisted AI chat threads and their messages.
 */
@Dao
interface ChatDao {
    @Query(
        """
        SELECT
            t.*,
            (SELECT COUNT(*) FROM chat_messages m WHERE m.threadId = t.id) AS messageCount,
            (SELECT SUBSTR(m.content, 1, 140) FROM chat_messages m WHERE m.threadId = t.id ORDER BY m.sequenceOrder DESC, m.timestamp DESC LIMIT 1) AS lastMessagePreview
        FROM chat_threads t
        ORDER BY t.isPinned DESC, t.updatedAt DESC
        """,
    )
    fun observeThreadSummaries(): Flow<List<ChatThreadSummaryRow>>

    @Query(
        """
        SELECT
            t.*,
            (SELECT COUNT(*) FROM chat_messages m WHERE m.threadId = t.id) AS messageCount,
            (SELECT SUBSTR(m.content, 1, 140) FROM chat_messages m WHERE m.threadId = t.id ORDER BY m.sequenceOrder DESC, m.timestamp DESC LIMIT 1) AS lastMessagePreview
        FROM chat_threads t
        WHERE t.title LIKE '%' || :query || '%'
           OR EXISTS (
               SELECT 1 FROM chat_messages m
               WHERE m.threadId = t.id AND m.content LIKE '%' || :query || '%'
           )
        ORDER BY t.isPinned DESC, t.updatedAt DESC
        """,
    )
    fun searchThreadSummaries(query: String): Flow<List<ChatThreadSummaryRow>>

    @Query("SELECT * FROM chat_threads WHERE id = :threadId LIMIT 1")
    fun observeThread(threadId: String): Flow<ChatThreadEntity?>

    @Query("SELECT * FROM chat_threads WHERE id = :threadId LIMIT 1")
    suspend fun getThreadById(threadId: String): ChatThreadEntity?

    @Query("SELECT * FROM chat_messages WHERE threadId = :threadId ORDER BY sequenceOrder ASC, timestamp ASC")
    fun observeMessages(threadId: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT COALESCE(MAX(sequenceOrder), -1) + 1 FROM chat_messages WHERE threadId = :threadId")
    suspend fun getNextSequenceOrder(threadId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThread(thread: ChatThreadEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(message: ChatMessageEntity)

    @Query("UPDATE chat_threads SET title = :title, updatedAt = :updatedAt WHERE id = :threadId")
    suspend fun updateThreadTitle(
        threadId: String,
        title: String,
        updatedAt: Long,
    ): Int

    @Query("UPDATE chat_threads SET language = :language, updatedAt = :updatedAt WHERE id = :threadId")
    suspend fun updateThreadLanguage(
        threadId: String,
        language: String?,
        updatedAt: Long,
    ): Int

    @Query("UPDATE chat_threads SET isPinned = :isPinned WHERE id = :threadId")
    suspend fun updateThreadPinned(
        threadId: String,
        isPinned: Boolean,
    ): Int

    @Query("UPDATE chat_threads SET updatedAt = :updatedAt WHERE id = :threadId")
    suspend fun touchThread(
        threadId: String,
        updatedAt: Long,
    ): Int

    @Query("DELETE FROM chat_threads WHERE id = :threadId")
    suspend fun deleteThread(threadId: String): Int

    @Query("DELETE FROM chat_threads WHERE isPinned = 0")
    suspend fun deleteUnpinnedThreads(): Int

    @Query("DELETE FROM chat_threads")
    suspend fun deleteAllThreads(): Int

    /**
     * Prunes oldest unpinned threads (`isPinned = 0`), retaining at most [keepCount].
     * Pinned threads (`isPinned = 1`) are never pruned.
     * Associated messages are deleted automatically via foreign-key CASCADE.
     */
    @Query(
        """
        DELETE FROM chat_threads
        WHERE isPinned = 0
          AND id NOT IN (
            SELECT id FROM chat_threads
            WHERE isPinned = 0
            ORDER BY updatedAt DESC
            LIMIT :keepCount
          )
        """,
    )
    suspend fun pruneUnpinnedThreads(keepCount: Int): Int
}
