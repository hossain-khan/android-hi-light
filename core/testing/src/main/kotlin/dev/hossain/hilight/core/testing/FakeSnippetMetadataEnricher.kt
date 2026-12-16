package dev.hossain.hilight.core.testing

import dev.hossain.hilight.core.data.SnippetMetadataEnricher

class FakeSnippetMetadataEnricher : SnippetMetadataEnricher {
    data class ScheduledEnrichment(
        val snippetId: Long,
        val initialTitle: String,
    )

    val scheduledEnrichments = mutableListOf<ScheduledEnrichment>()

    override fun scheduleEnrichment(
        snippetId: Long,
        initialTitle: String,
    ) {
        scheduledEnrichments.add(ScheduledEnrichment(snippetId = snippetId, initialTitle = initialTitle))
    }
}
