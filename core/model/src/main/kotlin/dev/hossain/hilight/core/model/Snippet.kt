package dev.hossain.hilight.core.model

data class Snippet(
    val id: Long = 0,
    val title: String,
    val code: String,
    val language: String? = null,
    val detectedLanguage: String? = null,
    val source: SnippetSource = SnippetSource.AUTHORED,
    val sourceUrl: String? = null,
    val isSaved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val lastViewedAt: Long = System.currentTimeMillis(),
    val tags: List<Tag> = emptyList(),
)
