package dev.hossain.hilight.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SnippetDao {
    @Transaction
    @Query("SELECT * FROM snippets WHERE isSaved = 0 ORDER BY lastViewedAt DESC")
    fun observeRecents(): Flow<List<SnippetWithTags>>

    @Transaction
    @Query("SELECT * FROM snippets WHERE isSaved = 1 ORDER BY updatedAt DESC")
    fun observeSaved(): Flow<List<SnippetWithTags>>

    @Transaction
    @Query("SELECT * FROM snippets WHERE id = :id")
    fun observeSnippetById(id: Long): Flow<SnippetWithTags?>

    @Transaction
    @Query("SELECT * FROM snippets WHERE id = :id")
    suspend fun getSnippetById(id: Long): SnippetWithTags?

    @Transaction
    @Query(
        """
        SELECT snippets.* FROM snippets
        JOIN snippets_fts ON snippets.id = snippets_fts.rowid
        WHERE snippets_fts MATCH :query AND snippets.isSaved = :isSaved
        ORDER BY CASE WHEN :isSaved = 1 THEN snippets.updatedAt ELSE snippets.lastViewedAt END DESC
        """,
    )
    fun searchSnippets(
        query: String,
        isSaved: Boolean,
    ): Flow<List<SnippetWithTags>>

    @Transaction
    @Query(
        """
        SELECT snippets.* FROM snippets
        JOIN snippets_fts ON snippets.id = snippets_fts.rowid
        WHERE snippets_fts MATCH :query
        ORDER BY snippets.lastViewedAt DESC
        """,
    )
    fun searchAll(query: String): Flow<List<SnippetWithTags>>

    @Transaction
    @Query(
        """
        SELECT * FROM snippets
        WHERE language = :language AND isSaved = :isSaved
        ORDER BY CASE WHEN :isSaved = 1 THEN updatedAt ELSE lastViewedAt END DESC
        """,
    )
    fun filterByLanguage(
        language: String,
        isSaved: Boolean,
    ): Flow<List<SnippetWithTags>>

    @Transaction
    @Query(
        """
        SELECT snippets.* FROM snippets
        JOIN snippet_tags ON snippets.id = snippet_tags.snippetId
        JOIN tags ON snippet_tags.tagId = tags.id
        WHERE tags.name = :tagName AND snippets.isSaved = :isSaved
        ORDER BY CASE WHEN :isSaved = 1 THEN snippets.updatedAt ELSE snippets.lastViewedAt END DESC
        """,
    )
    fun filterByTag(
        tagName: String,
        isSaved: Boolean,
    ): Flow<List<SnippetWithTags>>

    @Query("UPDATE snippets SET isSaved = :isSaved, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateSavedStatus(
        id: Long,
        isSaved: Boolean,
        updatedAt: Long,
    ): Int

    @Query("UPDATE snippets SET lastViewedAt = :lastViewedAt WHERE id = :id")
    suspend fun updateLastViewedAt(
        id: Long,
        lastViewedAt: Long,
    ): Int

    @Query(
        """
        DELETE FROM snippets
        WHERE isSaved = 0
          AND id NOT IN (
            SELECT id FROM snippets
            WHERE isSaved = 0
            ORDER BY lastViewedAt DESC
            LIMIT :keepCount
          )
        """,
    )
    suspend fun pruneRecents(keepCount: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnippet(snippet: SnippetEntity): Long

    @Update
    suspend fun updateSnippet(snippet: SnippetEntity): Int

    @Delete
    suspend fun deleteSnippet(snippet: SnippetEntity): Int

    @Query("DELETE FROM snippets WHERE id = :id")
    suspend fun deleteSnippetById(id: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: TagEntity): Long

    @Query("SELECT * FROM tags WHERE name = :name LIMIT 1")
    suspend fun getTagByName(name: String): TagEntity?

    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun observeAllTags(): Flow<List<TagEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSnippetTagCrossRef(crossRef: SnippetTagCrossRef)

    @Query("DELETE FROM snippet_tags WHERE snippetId = :snippetId")
    suspend fun deleteTagsForSnippet(snippetId: Long): Int

    @Transaction
    suspend fun upsertSnippetWithTags(
        snippet: SnippetEntity,
        tagNames: List<String>,
    ): Long {
        val snippetId =
            if (snippet.id == 0L) {
                insertSnippet(snippet)
            } else {
                updateSnippet(snippet)
                snippet.id
            }

        deleteTagsForSnippet(snippetId)

        for (rawName in tagNames) {
            val trimmed = rawName.trim()
            if (trimmed.isEmpty()) continue
            val existing = getTagByName(trimmed)
            val tagId =
                existing?.id ?: insertTag(TagEntity(name = trimmed)).let { insertedId ->
                    if (insertedId == -1L) getTagByName(trimmed)?.id ?: -1L else insertedId
                }
            if (tagId != -1L) {
                insertSnippetTagCrossRef(SnippetTagCrossRef(snippetId = snippetId, tagId = tagId))
            }
        }
        return snippetId
    }
}
