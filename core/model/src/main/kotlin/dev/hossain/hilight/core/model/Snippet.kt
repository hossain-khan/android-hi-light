package dev.hossain.hilight.core.model

/**
 * Domain model representing a code snippet.
 *
 * Snippets can be either:
 * - Saved (`isSaved = true`): Explicitly stored in the user's permanent notebook.
 * - Recents (`isSaved = false`): Transient history from recent views, shares, or chats (pruned automatically).
 *
 * @property id Unique persistent ID (0 when unsaved/new).
 * @property title Human-readable title or label for the snippet.
 * @property code The raw code snippet content.
 * @property language User-chosen or canonical programming language identifier (e.g., "kotlin", "python").
 * @property detectedLanguage Automatically detected language from the syntax engine, if any.
 * @property source The origin of the snippet (e.g. authored, chat, shared, file, url).
 * @property sourceUrl Optional URL from which the snippet was imported.
 * @property isSaved True if explicitly preserved in the notebook; false if transient recents.
 * @property createdAt Epoch timestamp when the snippet was first recorded.
 * @property updatedAt Epoch timestamp of the last edit or status update.
 * @property lastViewedAt Epoch timestamp of the last time the snippet was opened/viewed.
 * @property tags Associated metadata tags.
 */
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
) {
    /**
     * Unique content fingerprint used to identify and match code snippets across chat, editor, and notebook.
     */
    val fingerprint: String get() = snippetFingerprint(code)
}

/**
 * Computes a normalized fingerprint for code content to uniquely identify snippets across chat and notebook.
 *
 * Normalizes CRLF newlines to LF and trims leading/trailing whitespace so that slight formatting variations
 * in emitted code fences do not produce different fingerprints.
 */
fun snippetFingerprint(code: String): String = code.replace("\r\n", "\n").trim()

/**
 * Standard user notification and snackbar feedback strings for snippet actions.
 */
object SnippetNotificationMessages {
    const val RECENTS_EXPLANATION =
        "Recents automatically keep your 50 most recent items. Tap bookmark to keep forever."
    const val MOVED_TO_RECENTS = "Moved to Recents (auto-clears after 50 items)"
    const val SAVED_TO_NOTEBOOK = "Snippet saved to notebook"
    const val SNIPPET_DELETED = "Snippet deleted"
}
