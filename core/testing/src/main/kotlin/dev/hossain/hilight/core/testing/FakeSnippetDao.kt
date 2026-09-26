package dev.hossain.hilight.core.testing

import dev.hossain.hilight.core.database.SnippetDao
import dev.hossain.hilight.core.database.SnippetEntity
import dev.hossain.hilight.core.database.SnippetTagCrossRef
import dev.hossain.hilight.core.database.SnippetWithTags
import dev.hossain.hilight.core.database.TagEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class FakeSnippetDao : SnippetDao {
    private var nextSnippetId = 1L
    private var nextTagId = 1L

    val snippetsState = MutableStateFlow<Map<Long, SnippetEntity>>(emptyMap())
    val tagsState = MutableStateFlow<Map<Long, TagEntity>>(emptyMap())
    val crossRefsState = MutableStateFlow<List<SnippetTagCrossRef>>(emptyList())

    private fun getSnippetsWithTags(): List<SnippetWithTags> {
        val snippets = snippetsState.value
        val tags = tagsState.value
        val crossRefs = crossRefsState.value

        return snippets.values.map { entity ->
            val tagIds = crossRefs.filter { it.snippetId == entity.id }.map { it.tagId }
            val matchingTags = tagIds.mapNotNull { tags[it] }
            SnippetWithTags(snippet = entity, tags = matchingTags)
        }
    }

    override fun observeRecents(): Flow<List<SnippetWithTags>> =
        snippetsState.map {
            getSnippetsWithTags()
                .filter { !it.snippet.isSaved }
                .sortedByDescending { it.snippet.lastViewedAt }
        }

    override fun observeSaved(): Flow<List<SnippetWithTags>> =
        snippetsState.map {
            getSnippetsWithTags()
                .filter { it.snippet.isSaved }
                .sortedByDescending { it.snippet.updatedAt }
        }

    override fun observeAll(): Flow<List<SnippetWithTags>> =
        snippetsState.map {
            getSnippetsWithTags()
                .sortedByDescending { it.snippet.updatedAt }
        }

    override fun observeSnippetById(id: Long): Flow<SnippetWithTags?> =
        snippetsState.map {
            getSnippetsWithTags().find { it.snippet.id == id }
        }

    override suspend fun getSnippetById(id: Long): SnippetWithTags? = getSnippetsWithTags().find { it.snippet.id == id }

    override suspend fun getSavedSnippetByCode(
        code: String,
        trimmedCode: String,
    ): SnippetWithTags? =
        getSnippetsWithTags().find {
            it.snippet.isSaved && (it.snippet.code == code || it.snippet.code == trimmedCode || it.snippet.code.trim() == trimmedCode)
        }

    override fun searchSnippets(
        query: String,
        isSaved: Boolean,
    ): Flow<List<SnippetWithTags>> =
        snippetsState.map {
            val normalizedQuery = query.removeSuffix("*").lowercase()
            getSnippetsWithTags()
                .filter { it.snippet.isSaved == isSaved }
                .filter {
                    it.snippet.title
                        .lowercase()
                        .contains(normalizedQuery) ||
                        it.snippet.code
                            .lowercase()
                            .contains(normalizedQuery)
                }.sortedByDescending { if (isSaved) it.snippet.updatedAt else it.snippet.lastViewedAt }
        }

    override fun searchAll(query: String): Flow<List<SnippetWithTags>> =
        snippetsState.map {
            val normalizedQuery = query.removeSuffix("*").lowercase()
            getSnippetsWithTags()
                .filter {
                    it.snippet.title
                        .lowercase()
                        .contains(normalizedQuery) ||
                        it.snippet.code
                            .lowercase()
                            .contains(normalizedQuery)
                }.sortedByDescending { it.snippet.lastViewedAt }
        }

    override fun filterByLanguage(
        language: String,
        isSaved: Boolean,
    ): Flow<List<SnippetWithTags>> =
        snippetsState.map {
            getSnippetsWithTags()
                .filter { it.snippet.isSaved == isSaved && it.snippet.language.equals(language, ignoreCase = true) }
                .sortedByDescending { if (isSaved) it.snippet.updatedAt else it.snippet.lastViewedAt }
        }

    override fun filterByTag(
        tagName: String,
        isSaved: Boolean,
    ): Flow<List<SnippetWithTags>> =
        snippetsState.map {
            getSnippetsWithTags()
                .filter { it.snippet.isSaved == isSaved }
                .filter { item -> item.tags.any { it.name.equals(tagName, ignoreCase = true) } }
                .sortedByDescending { if (isSaved) it.snippet.updatedAt else it.snippet.lastViewedAt }
        }

    override fun filterByLanguageAll(language: String): Flow<List<SnippetWithTags>> =
        snippetsState.map {
            getSnippetsWithTags()
                .filter { it.snippet.language.equals(language, ignoreCase = true) }
                .sortedByDescending { it.snippet.updatedAt }
        }

    override fun filterByTagAll(tagName: String): Flow<List<SnippetWithTags>> =
        snippetsState.map {
            getSnippetsWithTags()
                .filter { item -> item.tags.any { it.name.equals(tagName, ignoreCase = true) } }
                .sortedByDescending { it.snippet.updatedAt }
        }

    override suspend fun updateSavedStatus(
        id: Long,
        isSaved: Boolean,
        updatedAt: Long,
    ): Int {
        val current = snippetsState.value[id] ?: return 0
        val updated = current.copy(isSaved = isSaved, updatedAt = updatedAt)
        snippetsState.value = snippetsState.value + (id to updated)
        return 1
    }

    override suspend fun updateLastViewedAt(
        id: Long,
        lastViewedAt: Long,
    ): Int {
        val current = snippetsState.value[id] ?: return 0
        val updated = current.copy(lastViewedAt = lastViewedAt)
        snippetsState.value = snippetsState.value + (id to updated)
        return 1
    }

    override suspend fun pruneRecents(keepCount: Int): Int {
        val recents =
            snippetsState.value.values
                .filter { !it.isSaved }
                .sortedByDescending { it.lastViewedAt }

        if (recents.size <= keepCount) return 0

        val toDelete = recents.drop(keepCount)
        val deleteIds = toDelete.map { it.id }.toSet()

        snippetsState.value = snippetsState.value.filterKeys { it !in deleteIds }
        crossRefsState.value = crossRefsState.value.filter { it.snippetId !in deleteIds }
        return toDelete.size
    }

    override suspend fun insertSnippet(snippet: SnippetEntity): Long {
        val id = if (snippet.id == 0L) nextSnippetId++ else snippet.id
        val newSnippet = snippet.copy(id = id)
        snippetsState.value = snippetsState.value + (id to newSnippet)
        return id
    }

    override suspend fun updateSnippet(snippet: SnippetEntity): Int {
        if (!snippetsState.value.containsKey(snippet.id)) return 0
        snippetsState.value = snippetsState.value + (snippet.id to snippet)
        return 1
    }

    override suspend fun deleteSnippet(snippet: SnippetEntity): Int = deleteSnippetById(snippet.id)

    override suspend fun deleteSnippetById(id: Long): Int {
        if (!snippetsState.value.containsKey(id)) return 0
        snippetsState.value = snippetsState.value - id
        crossRefsState.value = crossRefsState.value.filter { it.snippetId != id }
        return 1
    }

    override suspend fun insertTag(tag: TagEntity): Long {
        val existing = getTagByName(tag.name)
        if (existing != null) return -1L

        val id = if (tag.id == 0L) nextTagId++ else tag.id
        val newTag = tag.copy(id = id)
        tagsState.value = tagsState.value + (id to newTag)
        return id
    }

    override suspend fun getTagByName(name: String): TagEntity? = tagsState.value.values.find { it.name.equals(name, ignoreCase = true) }

    override fun observeAllTags(): Flow<List<TagEntity>> = tagsState.map { it.values.sortedBy { tag -> tag.name } }

    override suspend fun insertSnippetTagCrossRef(crossRef: SnippetTagCrossRef) {
        val current = crossRefsState.value
        if (current.none { it.snippetId == crossRef.snippetId && it.tagId == crossRef.tagId }) {
            crossRefsState.value = current + crossRef
        }
    }

    override suspend fun deleteTagsForSnippet(snippetId: Long): Int {
        val initialSize = crossRefsState.value.size
        crossRefsState.value = crossRefsState.value.filter { it.snippetId != snippetId }
        return initialSize - crossRefsState.value.size
    }

    override suspend fun upsertSnippetWithTags(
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

    override suspend fun restoreSnippetWithTags(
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
