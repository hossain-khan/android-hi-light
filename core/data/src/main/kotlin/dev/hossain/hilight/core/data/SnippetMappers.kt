package dev.hossain.hilight.core.data

import dev.hossain.hilight.core.database.SnippetEntity
import dev.hossain.hilight.core.database.SnippetWithTags
import dev.hossain.hilight.core.model.Snippet
import dev.hossain.hilight.core.model.Tag

fun SnippetWithTags.toDomain(): Snippet =
    Snippet(
        id = snippet.id,
        title = snippet.title,
        code = snippet.code,
        language = snippet.language,
        detectedLanguage = snippet.detectedLanguage,
        source = snippet.source,
        sourceUrl = snippet.sourceUrl,
        isSaved = snippet.isSaved,
        createdAt = snippet.createdAt,
        updatedAt = snippet.updatedAt,
        lastViewedAt = snippet.lastViewedAt,
        tags = tags.map { Tag(id = it.id, name = it.name) },
    )

fun Snippet.toEntity(): SnippetEntity =
    SnippetEntity(
        id = id,
        title = title,
        code = code,
        language = language,
        detectedLanguage = detectedLanguage,
        source = source,
        sourceUrl = sourceUrl,
        isSaved = isSaved,
        createdAt = createdAt,
        updatedAt = updatedAt,
        lastViewedAt = lastViewedAt,
    )
