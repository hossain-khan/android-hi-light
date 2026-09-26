package dev.hossain.hilight.core.testing

import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.SnippetDraft
import dev.hossain.hilight.core.model.Tag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.util.concurrent.atomic.AtomicLong

class FakeSnippetRepository(
    initialSnippets: List<Snippet> = emptyList(),
) : SnippetRepository {
    private val snippetsFlow = MutableStateFlow(initialSnippets)
    private val nextId = AtomicLong(initialSnippets.maxOfOrNull { it.id }?.plus(1) ?: 1L)

    override val allSnippets: Flow<List<Snippet>> = snippetsFlow.asStateFlow()

    override val recents: Flow<List<Snippet>> =
        snippetsFlow.map { list ->
            list.filter { !it.isSaved }.sortedByDescending { it.lastViewedAt }
        }

    override val saved: Flow<List<Snippet>> =
        snippetsFlow.map { list ->
            list.filter { it.isSaved }.sortedByDescending { it.updatedAt }
        }

    override fun getSnippet(id: Long): Flow<Snippet?> = snippetsFlow.map { list -> list.find { it.id == id } }

    override suspend fun getSnippetSync(id: Long): Snippet? = snippetsFlow.value.find { it.id == id }

    override suspend fun findSavedSnippetByCode(code: String): Snippet? {
        val trimmed = code.trim()
        return snippetsFlow.value.find { it.isSaved && (it.code == code || it.code.trim() == trimmed) }
    }

    override fun search(
        query: String,
        isSaved: Boolean?,
    ): Flow<List<Snippet>> =
        snippetsFlow.map { list ->
            list.filter {
                (isSaved == null || it.isSaved == isSaved) &&
                    (it.title.contains(query, ignoreCase = true) || it.code.contains(query, ignoreCase = true))
            }
        }

    override fun searchAll(query: String): Flow<List<Snippet>> =
        snippetsFlow.map { list ->
            list.filter { it.title.contains(query, ignoreCase = true) || it.code.contains(query, ignoreCase = true) }
        }

    override fun filterByLanguage(
        language: String,
        isSaved: Boolean?,
    ): Flow<List<Snippet>> =
        snippetsFlow.map { list ->
            list.filter {
                (isSaved == null || it.isSaved == isSaved) &&
                    it.language.equals(language, ignoreCase = true)
            }
        }

    override fun filterByTag(
        tagName: String,
        isSaved: Boolean?,
    ): Flow<List<Snippet>> =
        snippetsFlow.map { list ->
            list.filter {
                (isSaved == null || it.isSaved == isSaved) &&
                    it.tags.any { tag -> tag.name.equals(tagName, ignoreCase = true) }
            }
        }

    override suspend fun saveSnippet(
        draft: SnippetDraft,
        tags: List<String>,
        isSaved: Boolean,
    ): Long {
        val id = nextId.getAndIncrement()
        val now = System.currentTimeMillis()
        val newSnippet =
            Snippet(
                id = id,
                title = draft.title.orEmpty(),
                code = draft.code,
                language = draft.language,
                detectedLanguage = draft.detectedLanguage,
                source = draft.source,
                sourceUrl = draft.sourceUrl,
                tags = tags.map { Tag(name = it) },
                isSaved = isSaved,
                createdAt = now,
                updatedAt = now,
                lastViewedAt = now,
            )
        snippetsFlow.value = snippetsFlow.value + newSnippet
        if (!isSaved) {
            pruneRecents(50)
        }
        return id
    }

    override suspend fun updateSnippet(snippet: Snippet) {
        snippetsFlow.value =
            snippetsFlow.value.map {
                if (it.id == snippet.id) snippet.copy(updatedAt = System.currentTimeMillis()) else it
            }
    }

    override suspend fun setSaved(
        id: Long,
        isSaved: Boolean,
    ) {
        snippetsFlow.value =
            snippetsFlow.value.map {
                if (it.id == id) it.copy(isSaved = isSaved, updatedAt = System.currentTimeMillis()) else it
            }
    }

    override suspend fun markViewed(id: Long) {
        snippetsFlow.value =
            snippetsFlow.value.map {
                if (it.id == id) it.copy(lastViewedAt = System.currentTimeMillis()) else it
            }
    }

    override suspend fun deleteSnippet(id: Long) {
        snippetsFlow.value = snippetsFlow.value.filter { it.id != id }
    }

    override suspend fun restoreSnippet(snippet: Snippet) {
        val current = snippetsFlow.value.filter { it.id != snippet.id }
        snippetsFlow.value = current + snippet
    }

    override suspend fun pruneRecents(keepCount: Int): Int {
        val recents = snippetsFlow.value.filter { !it.isSaved }.sortedByDescending { it.lastViewedAt }
        if (recents.size <= keepCount) return 0
        val toKeep = recents.take(keepCount).map { it.id }.toSet()
        val before = snippetsFlow.value.size
        snippetsFlow.value = snippetsFlow.value.filter { it.isSaved || it.id in toKeep }
        return before - snippetsFlow.value.size
    }
}
