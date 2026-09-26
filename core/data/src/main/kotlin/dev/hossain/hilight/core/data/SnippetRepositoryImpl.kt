package dev.hossain.hilight.core.data

import dev.hossain.hilight.core.database.SnippetDao
import dev.hossain.hilight.core.database.SnippetEntity
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetDraft
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [SnippetRepository] providing the single source of truth for code snippets.
 *
 * ### Architectural Responsibilities:
 * 1. **Data Gateway Seam**: Per project architecture rules, `:core:data` is the only module that interacts
 *    with Room database DAOs. Features interact exclusively via this repository interface.
 * 2. **Thread Confinement**: All Room query executions and writes are explicitly dispatched on [ioDispatcher]
 *    via [flowOn] and [withContext], ensuring the UI thread is never blocked.
 * 3. **Deterministic Recents Pruning**:
 *    - Unsaved snippets (`isSaved = false`) represent transient history (e.g. from system share intents or chat views).
 *    - Whenever an unsaved snippet is persisted in [saveSnippet], the recents list is pruned to keep at most 50 items
 *      ([SnippetDao.pruneRecents]), preventing unbounded database growth.
 *    - User-saved notebook snippets (`isSaved = true`) are exempt from automatic pruning and remain until explicitly deleted.
 * 4. **Content-Addressable Snippet Correlating**:
 *    - [findSavedSnippetByCode] allows caller features (e.g. LLM chat markdown code blocks) to query whether a
 *      given piece of code has already been saved to the notebook, updating UI buttons dynamically.
 * 5. **Full-Text Search (FTS4)**:
 *    - [formatFtsQuery] normalizes user search terms, auto-appending prefix wildcards (`*`) for responsive type-ahead
 *      search matches without syntax errors in SQLite FTS.
 */
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class SnippetRepositoryImpl(
    private val snippetDao: SnippetDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SnippetRepository {
    override val recents: Flow<List<Snippet>> =
        snippetDao
            .observeRecents()
            .map { list -> list.map { it.toDomain() } }
            .flowOn(ioDispatcher)

    override val saved: Flow<List<Snippet>> =
        snippetDao
            .observeSaved()
            .map { list -> list.map { it.toDomain() } }
            .flowOn(ioDispatcher)

    override val allSnippets: Flow<List<Snippet>> =
        snippetDao
            .observeAll()
            .map { list -> list.map { it.toDomain() } }
            .flowOn(ioDispatcher)

    override fun getSnippet(id: Long): Flow<Snippet?> =
        snippetDao
            .observeSnippetById(id)
            .map { it?.toDomain() }
            .flowOn(ioDispatcher)

    override suspend fun getSnippetSync(id: Long): Snippet? =
        withContext(ioDispatcher) {
            snippetDao.getSnippetById(id)?.toDomain()
        }

    override suspend fun findSavedSnippetByCode(code: String): Snippet? =
        withContext(ioDispatcher) {
            snippetDao.getSavedSnippetByCode(code)?.toDomain()
        }

    override fun search(
        query: String,
        isSaved: Boolean?,
    ): Flow<List<Snippet>> =
        if (isSaved == null) {
            searchAll(query)
        } else {
            snippetDao
                .searchSnippets(query = formatFtsQuery(query), isSaved = isSaved)
                .map { list -> list.map { it.toDomain() } }
                .flowOn(ioDispatcher)
        }

    override fun searchAll(query: String): Flow<List<Snippet>> =
        snippetDao
            .searchAll(query = formatFtsQuery(query))
            .map { list -> list.map { it.toDomain() } }
            .flowOn(ioDispatcher)

    override fun filterByLanguage(
        language: String,
        isSaved: Boolean?,
    ): Flow<List<Snippet>> =
        if (isSaved == null) {
            snippetDao
                .filterByLanguageAll(language = language)
                .map { list -> list.map { it.toDomain() } }
                .flowOn(ioDispatcher)
        } else {
            snippetDao
                .filterByLanguage(language = language, isSaved = isSaved)
                .map { list -> list.map { it.toDomain() } }
                .flowOn(ioDispatcher)
        }

    override fun filterByTag(
        tagName: String,
        isSaved: Boolean?,
    ): Flow<List<Snippet>> =
        if (isSaved == null) {
            snippetDao
                .filterByTagAll(tagName = tagName)
                .map { list -> list.map { it.toDomain() } }
                .flowOn(ioDispatcher)
        } else {
            snippetDao
                .filterByTag(tagName = tagName, isSaved = isSaved)
                .map { list -> list.map { it.toDomain() } }
                .flowOn(ioDispatcher)
        }

    override suspend fun saveSnippet(
        draft: SnippetDraft,
        tags: List<String>,
        isSaved: Boolean,
    ): Long =
        withContext(ioDispatcher) {
            val now = System.currentTimeMillis()
            val entity =
                SnippetEntity(
                    id = 0L,
                    title = draft.title.orEmpty(),
                    code = draft.code,
                    language = draft.language,
                    detectedLanguage = draft.detectedLanguage,
                    source = draft.source,
                    sourceUrl = draft.sourceUrl,
                    isSaved = isSaved,
                    createdAt = now,
                    updatedAt = now,
                    lastViewedAt = now,
                )
            val snippetId = snippetDao.upsertSnippetWithTags(entity, tags)
            if (!isSaved) {
                snippetDao.pruneRecents(keepCount = 50)
            }
            snippetId
        }

    override suspend fun updateSnippet(snippet: Snippet): Unit =
        withContext(ioDispatcher) {
            val now = System.currentTimeMillis()
            val updated = snippet.copy(updatedAt = now)
            snippetDao.upsertSnippetWithTags(
                snippet = updated.toEntity(),
                tagNames = updated.tags.map { it.name },
            )
        }

    override suspend fun setSaved(
        id: Long,
        isSaved: Boolean,
    ): Unit =
        withContext(ioDispatcher) {
            val now = System.currentTimeMillis()
            snippetDao.updateSavedStatus(id = id, isSaved = isSaved, updatedAt = now)
        }

    override suspend fun markViewed(id: Long): Unit =
        withContext(ioDispatcher) {
            val now = System.currentTimeMillis()
            snippetDao.updateLastViewedAt(id = id, lastViewedAt = now)
        }

    override suspend fun deleteSnippet(id: Long): Unit =
        withContext(ioDispatcher) {
            snippetDao.deleteSnippetById(id)
        }

    override suspend fun restoreSnippet(snippet: Snippet): Unit =
        withContext(ioDispatcher) {
            snippetDao.restoreSnippetWithTags(
                snippet = snippet.toEntity(),
                tagNames = snippet.tags.map { it.name },
            )
        }

    override suspend fun pruneRecents(keepCount: Int): Int =
        withContext(ioDispatcher) {
            snippetDao.pruneRecents(keepCount = keepCount)
        }

    private fun formatFtsQuery(rawQuery: String): String {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return ""
        // Append wildcard if not already present and not quoted
        return if (!trimmed.endsWith("*") && !trimmed.startsWith("\"")) {
            "$trimmed*"
        } else {
            trimmed
        }
    }
}
