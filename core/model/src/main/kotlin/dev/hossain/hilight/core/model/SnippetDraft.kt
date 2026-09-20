package dev.hossain.hilight.core.model

data class SnippetDraft(
    val code: String,
    val title: String? = null,
    val language: String? = null,
    val detectedLanguage: String? = null,
    val source: SnippetSource = SnippetSource.AUTHORED,
    val sourceUrl: String? = null,
)
