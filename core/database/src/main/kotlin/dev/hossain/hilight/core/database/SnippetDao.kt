package dev.hossain.hilight.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for interacting with snippets, tags, and search index tables in Room.
 *
 * Encapsulates:
 * - Querying and observing recents (`isSaved = 0`) and notebook saved snippets (`isSaved = 1`).
 * - Full-text search (FTS4 via [SnippetFts]) matching on title, code, and notes.
 * - Language and tag filtering.
 * - Deterministic recents pruning (keeping up to a bounded count such as 50 items).
 * - Multi-table atomic upsert of a snippet and its associated tags via [upsertSnippetWithTags].
 */
@Dao
interface SnippetDao {
    /**
     * Observes all recent (transient) snippets (`isSaved = 0`), ordered by [SnippetEntity.lastViewedAt] descending.
     */
    @Transaction
    @Query("SELECT * FROM snippets WHERE isSaved = 0 ORDER BY lastViewedAt DESC")
    fun observeRecents(): Flow<List<SnippetWithTags>>

    /**
     * Observes all notebook saved snippets (`isSaved = 1`), ordered by [SnippetEntity.updatedAt] descending.
     */
    @Transaction
    @Query("SELECT * FROM snippets WHERE isSaved = 1 ORDER BY updatedAt DESC")
    fun observeSaved(): Flow<List<SnippetWithTags>>

    /**
     * Observes all snippets (both saved and recent), ordered by [SnippetEntity.updatedAt] descending.
     */
    @Transaction
    @Query("SELECT * FROM snippets ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<SnippetWithTags>>

    /**
     * Observes a specific snippet and its tags by its primary key [id].
     */
    @Transaction
    @Query("SELECT * FROM snippets WHERE id = :id")
    fun observeSnippetById(id: Long): Flow<SnippetWithTags?>

    /**
     * Retrieves a single snippet with tags by its primary key [id].
     */
    @Transaction
    @Query("SELECT * FROM snippets WHERE id = :id")
    suspend fun getSnippetById(id: Long): SnippetWithTags?

    /**
     * Finds a saved snippet (`isSaved = 1`) that matches the given [code] or [trimmedCode].
     *
     * Used for identifying if a generated code block in chat or stream is already preserved in the notebook.
     */
    @Transaction
    @Query("SELECT * FROM snippets WHERE (code = :code OR code = :trimmedCode) AND isSaved = 1 LIMIT 1")
    suspend fun getSavedSnippetByCode(
        code: String,
        trimmedCode: String = code.trim(),
    ): SnippetWithTags?

    /**
     * Performs a full-text search using SQLite FTS4 table `snippets_fts` scoped by [isSaved].
     *
     * @param query The FTS query string (e.g., token match or prefix query).
     * @param isSaved When `true`, searches saved notebook snippets; when `false`, searches recents.
     */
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

    /**
     * Performs a full-text search across all snippets (both recents and saved) using FTS4.
     */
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

    /**
     * Filters snippets by programming [language] and [isSaved] status.
     */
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

    /**
     * Filters snippets associated with a given [tagName] and [isSaved] status.
     */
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

    /**
     * Filters snippets across all sections (both saved and recent) by programming [language].
     */
    @Transaction
    @Query(
        """
        SELECT * FROM snippets
        WHERE language = :language
        ORDER BY updatedAt DESC
        """,
    )
    fun filterByLanguageAll(language: String): Flow<List<SnippetWithTags>>

    /**
     * Filters snippets across all sections (both saved and recent) associated with a given [tagName].
     */
    @Transaction
    @Query(
        """
        SELECT snippets.* FROM snippets
        JOIN snippet_tags ON snippets.id = snippet_tags.snippetId
        JOIN tags ON snippet_tags.tagId = tags.id
        WHERE tags.name = :tagName
        ORDER BY snippets.updatedAt DESC
        """,
    )
    fun filterByTagAll(tagName: String): Flow<List<SnippetWithTags>>

    /**
     * Updates the saved notebook state and timestamp for a snippet.
     *
     * @return The number of rows updated (0 or 1).
     */
    @Query("UPDATE snippets SET isSaved = :isSaved, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateSavedStatus(
        id: Long,
        isSaved: Boolean,
        updatedAt: Long,
    ): Int

    /**
     * Updates the [SnippetEntity.lastViewedAt] timestamp when a snippet is opened.
     */
    @Query("UPDATE snippets SET lastViewedAt = :lastViewedAt WHERE id = :id")
    suspend fun updateLastViewedAt(
        id: Long,
        lastViewedAt: Long,
    ): Int

    /**
     * Prunes transient recent snippets (`isSaved = 0`), keeping only the top [keepCount] most recently viewed.
     * Saved snippets (`isSaved = 1`) are never pruned.
     *
     * @param keepCount The maximum number of recent items to retain (e.g. 50).
     * @return Number of deleted stale recent rows.
     */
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

    /**
     * Inserts a new snippet entity into the database.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnippet(snippet: SnippetEntity): Long

    /**
     * Updates an existing snippet entity.
     */
    @Update
    suspend fun updateSnippet(snippet: SnippetEntity): Int

    /**
     * Deletes a snippet entity.
     */
    @Delete
    suspend fun deleteSnippet(snippet: SnippetEntity): Int

    /**
     * Deletes a snippet by its primary key [id].
     */
    @Query("DELETE FROM snippets WHERE id = :id")
    suspend fun deleteSnippetById(id: Long): Int

    /**
     * Inserts a tag entity if it doesn't already exist.
     *
     * @return The inserted row ID, or -1 if the tag already exists due to unique constraint.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: TagEntity): Long

    /**
     * Finds a tag by its case-sensitive [name].
     */
    @Query("SELECT * FROM tags WHERE name = :name LIMIT 1")
    suspend fun getTagByName(name: String): TagEntity?

    /**
     * Observes all existing tags sorted alphabetically by name.
     */
    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun observeAllTags(): Flow<List<TagEntity>>

    /**
     * Inserts a snippet-tag cross reference association.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSnippetTagCrossRef(crossRef: SnippetTagCrossRef)

    /**
     * Deletes all tag associations for a given snippet ID.
     */
    @Query("DELETE FROM snippet_tags WHERE snippetId = :snippetId")
    suspend fun deleteTagsForSnippet(snippetId: Long): Int

    /**
     * Atomically creates or updates a snippet and associates it with the provided [tagNames].
     *
     * Inserts new tags into the `tags` table as needed, removes outdated associations for the snippet,
     * and links the current set of tags via [SnippetTagCrossRef].
     *
     * @param snippet The snippet entity to persist. If `id == 0L`, it will be inserted as a new row.
     * @param tagNames The list of tag strings to attach to this snippet.
     * @return The persisted snippet's primary key ID.
     */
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

    /**
     * Re-inserts a previously deleted snippet entity (preserving its original [SnippetEntity.id])
     * and associates it with the provided [tagNames].
     */
    @Transaction
    suspend fun restoreSnippetWithTags(
        snippet: SnippetEntity,
        tagNames: List<String>,
    ): Long {
        insertSnippet(snippet)
        deleteTagsForSnippet(snippet.id)

        for (rawName in tagNames) {
            val trimmed = rawName.trim()
            if (trimmed.isEmpty()) continue
            val existing = getTagByName(trimmed)
            val tagId =
                existing?.id ?: insertTag(TagEntity(name = trimmed)).let { insertedId ->
                    if (insertedId == -1L) getTagByName(trimmed)?.id ?: -1L else insertedId
                }
            if (tagId != -1L) {
                insertSnippetTagCrossRef(SnippetTagCrossRef(snippetId = snippet.id, tagId = tagId))
            }
        }
        return snippet.id
    }
}
