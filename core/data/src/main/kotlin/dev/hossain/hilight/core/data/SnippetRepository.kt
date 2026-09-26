package dev.hossain.hilight.core.data

import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetDraft
import kotlinx.coroutines.flow.Flow

interface SnippetRepository {
    /**
     * Observes recent (unsaved) snippets, ordered by `lastViewedAt` descending.
     */
    val recents: Flow<List<Snippet>>

    /**
     * Observes saved snippets, ordered by `updatedAt` descending.
     */
    val saved: Flow<List<Snippet>>

    /**
     * Observes all snippets (both saved and recent), ordered by `updatedAt` descending.
     */
    val allSnippets: Flow<List<Snippet>>

    /**
     * Observes a single snippet by ID, or emits null if not found.
     */
    fun getSnippet(id: Long): Flow<Snippet?>

    /**
     * One-shot fetch for a single snippet by ID.
     */
    suspend fun getSnippetSync(id: Long): Snippet?

    /**
     * Finds an existing saved snippet whose code content matches the provided code.
     */
    suspend fun findSavedSnippetByCode(code: String): Snippet?

    /**
     * Searches snippets matching the given query via FTS.
     * If isSaved is true, searches Saved; if false, searches Recents; if null, searches all snippets.
     */
    fun search(
        query: String,
        isSaved: Boolean? = null,
    ): Flow<List<Snippet>>

    /**
     * Searches across all snippets (both Recents and Saved).
     */
    fun searchAll(query: String): Flow<List<Snippet>>

    /**
     * Filters snippets by language.
     * If isSaved is null, filters across all snippets.
     */
    fun filterByLanguage(
        language: String,
        isSaved: Boolean? = null,
    ): Flow<List<Snippet>>

    /**
     * Filters snippets by tag name.
     * If isSaved is null, filters across all snippets.
     */
    fun filterByTag(
        tagName: String,
        isSaved: Boolean? = null,
    ): Flow<List<Snippet>>

    /**
     * Saves a new snippet draft. Triggers pruning of Recents if unsaved.
     * Returns the generated snippet ID.
     */
    suspend fun saveSnippet(
        draft: SnippetDraft,
        tags: List<String> = emptyList(),
        isSaved: Boolean = false,
    ): Long

    /**
     * Updates an existing snippet and its tags.
     */
    suspend fun updateSnippet(snippet: Snippet)

    /**
     * Flips the `isSaved` status of a snippet, preserving id, tags, and provenance.
     */
    suspend fun setSaved(
        id: Long,
        isSaved: Boolean,
    )

    /**
     * Updates the `lastViewedAt` timestamp of a snippet.
     */
    suspend fun markViewed(id: Long)

    /**
     * Deletes a snippet and its cross-ref tag associations.
     */
    suspend fun deleteSnippet(id: Long)

    /**
     * Restores a previously deleted snippet with its original ID, properties, and tags.
     */
    suspend fun restoreSnippet(snippet: Snippet)

    /**
     * Prunes Recents to the newest [keepCount] (default 50) rows by `lastViewedAt`.
     */
    suspend fun pruneRecents(keepCount: Int = 50): Int
}
