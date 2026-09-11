package dev.hossain.hilight.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.hossain.hilight.core.model.SnippetSource

/**
 * Room database entity representing a code snippet in HiLight.
 *
 * ## Lifecycle & Provenance
 * Snippets exist in one of two lifecycle states controlled by [isSaved]:
 * 1. **Recents (`isSaved = false`)**: Ephemeral snippets captured automatically from incoming intents,
 *    shared URLs, or files. Recents are deterministically pruned to a maximum 50-row cap
 *    ordered by [lastViewedAt] descending.
 * 2. **Saved (`isSaved = true`)**: Explicitly saved snippets belonging to the user's permanent notebook.
 *    Saved snippets are immune to automatic recents pruning and persist until explicitly deleted.
 *
 * Code snippets from streaming chat can be uniquely matched and referred to via content fingerprinting
 * (see [dev.hossain.hilight.core.model.snippetFingerprint]).
 *
 * @property id Auto-generated primary key identifier.
 * @property title User-facing headline or summary of the snippet.
 * @property code Full syntax/source code string stored as raw text.
 * @property language User-selected or verified Highlight.js language identifier (e.g. `"kotlin"`, `"python"`).
 * @property detectedLanguage Auto-detected language guessed by heuristic or Highlight.js engine.
 * @property source Origin provenance of the snippet (e.g., [SnippetSource.CHAT], [SnippetSource.FILE], [SnippetSource.AUTHORED]).
 * @property sourceUrl Optional external URL from which the code was retrieved or shared.
 * @property isSaved Flag indicating whether this snippet is permanently saved in the notebook or an ephemeral recent.
 * @property createdAt Epoch millisecond timestamp when the record was initially inserted.
 * @property updatedAt Epoch millisecond timestamp when content or metadata was last modified.
 * @property lastViewedAt Epoch millisecond timestamp when the snippet was last inspected or opened.
 */
@Entity(tableName = "snippets")
data class SnippetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val code: String,
    val language: String?,
    val detectedLanguage: String?,
    val source: SnippetSource,
    val sourceUrl: String?,
    val isSaved: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val lastViewedAt: Long,
)
