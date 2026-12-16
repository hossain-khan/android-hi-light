package dev.hossain.hilight.core.data

/**
 * Schedules background enrichment of a saved snippet's title and tags.
 *
 * Implementations only run when the included Cloudflare Workers AI provider is selected
 * so non-Cloudflare / BYOK API tokens are never spent on background metadata generation.
 */
interface SnippetMetadataEnricher {
    fun scheduleEnrichment(
        snippetId: Long,
        initialTitle: String,
    )
}
