package dev.hossain.hilight.core.model

/**
 * Represents a persisted AI coding assistant conversation thread.
 */
data class ChatThread(
    val id: String,
    val title: String,
    val language: String? = null,
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
)

/**
 * Lightweight projection of a [ChatThread] for thread history lists and sidebars.
 */
data class ChatThreadSummary(
    val thread: ChatThread,
    val messageCount: Int,
    val lastMessagePreview: String?,
)

private val LEADING_MARKDOWN_REGEX = Regex("^[#>*`\\-\\s]+")
private val WHITESPACE_REGEX = Regex("\\s+")

/**
 * Derives a concise, readable thread title from the user's opening prompt.
 *
 * Strips leading Markdown syntax, collapses whitespace onto a single line, and trims to [maxLength].
 */
fun deriveThreadTitle(
    prompt: String,
    maxLength: Int = 60,
): String {
    val firstLine =
        prompt
            .lineSequence()
            .map { it.replace(LEADING_MARKDOWN_REGEX, "").trim() }
            .firstOrNull { it.isNotBlank() }
            ?.replace(WHITESPACE_REGEX, " ")
            ?.trim()
            .orEmpty()

    if (firstLine.isEmpty()) {
        return DEFAULT_CHAT_THREAD_TITLE
    }
    if (firstLine.length <= maxLength) {
        return firstLine
    }
    val safeLimit = (maxLength - 3).coerceAtLeast(1)
    return firstLine.take(safeLimit).trimEnd() + "..."
}

const val DEFAULT_CHAT_THREAD_TITLE = "New Conversation"

/**
 * Formats a persisted conversation thread and its [messages] as a portable Markdown document.
 */
fun formatThreadAsMarkdown(
    title: String,
    language: String?,
    messages: List<ChatMessage>,
): String =
    buildString {
        appendLine("# ${title.ifBlank { DEFAULT_CHAT_THREAD_TITLE }}")
        language?.takeIf { it.isNotBlank() }?.let { lang ->
            appendLine()
            appendLine("> Language: `$lang`")
        }
        messages.forEach { message ->
            appendLine()
            appendLine("---")
            appendLine()
            val speaker =
                when (message.role) {
                    ChatRole.USER -> "You"
                    ChatRole.ASSISTANT -> "Assistant"
                }
            appendLine("## $speaker")
            appendLine()
            appendLine(message.content.trim())
        }
    }.trimEnd() + "\n"
