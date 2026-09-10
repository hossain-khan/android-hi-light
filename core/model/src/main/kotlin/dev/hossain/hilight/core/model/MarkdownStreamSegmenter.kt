package dev.hossain.hilight.core.model

/**
 * Pure parser that splits streaming or static markdown text into interleaved
 * [ChatSegment.Prose] and [ChatSegment.Code] segments.
 *
 * Handles unterminated code fences gracefully so streaming code can be
 * highlighted progressively without flickering or syntax errors.
 */
object MarkdownStreamSegmenter {
    /**
     * Parses the given [markdown] into a list of [ChatSegment].
     */
    fun parse(markdown: String): List<ChatSegment> {
        if (markdown.isBlank()) return emptyList()

        val segments = mutableListOf<ChatSegment>()
        val lines = markdown.split("\n")

        var inCodeBlock = false
        var currentLang: String? = null
        val currentCodeLines = mutableListOf<String>()
        val currentProseLines = mutableListOf<String>()

        for (line in lines) {
            val trimmed = line.trimStart()
            if (!inCodeBlock) {
                if (trimmed.startsWith("```")) {
                    // Flush accumulated prose
                    if (currentProseLines.isNotEmpty()) {
                        val proseText = currentProseLines.joinToString("\n").trim()
                        if (proseText.isNotEmpty()) {
                            segments.add(ChatSegment.Prose(proseText))
                        }
                        currentProseLines.clear()
                    }

                    inCodeBlock = true
                    currentLang = trimmed.removePrefix("```").trim().takeIf { it.isNotEmpty() }
                    currentCodeLines.clear()
                } else {
                    currentProseLines.add(line)
                }
            } else {
                if (trimmed.startsWith("```")) {
                    // Closed code fence
                    val codeContent = currentCodeLines.joinToString("\n")
                    segments.add(
                        ChatSegment.Code(
                            language = currentLang,
                            code = codeContent,
                            isComplete = true,
                        ),
                    )
                    inCodeBlock = false
                    currentLang = null
                    currentCodeLines.clear()
                } else {
                    currentCodeLines.add(line)
                }
            }
        }

        // Handle trailing content
        if (inCodeBlock) {
            // Unterminated code fence (still streaming)
            val codeContent = currentCodeLines.joinToString("\n")
            segments.add(
                ChatSegment.Code(
                    language = currentLang,
                    code = codeContent,
                    isComplete = false,
                ),
            )
        } else if (currentProseLines.isNotEmpty()) {
            val proseText = currentProseLines.joinToString("\n").trim()
            if (proseText.isNotEmpty()) {
                segments.add(ChatSegment.Prose(proseText))
            }
        }

        return segments
    }
}
