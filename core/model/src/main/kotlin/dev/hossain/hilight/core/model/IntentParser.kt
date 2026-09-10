package dev.hossain.hilight.core.model

object IntentParser {
    fun parse(
        action: String?,
        mimeType: String?,
        text: String?,
        fileName: String? = null,
        subject: String? = null,
    ): SnippetDraft {
        val code = text.orEmpty()
        val source =
            when (action) {
                "android.intent.action.VIEW", "ACTION_VIEW" -> SnippetSource.FILE
                "android.intent.action.SEND", "ACTION_SEND" -> SnippetSource.SHARED
                else -> SnippetSource.AUTHORED
            }
        val language = fileName?.let { guessLanguageFromFileName(it) }
        val title = subject?.takeIf { it.isNotBlank() } ?: fileName

        return SnippetDraft(
            code = code,
            title = title,
            language = language,
            source = source,
            sourceUrl = null,
        )
    }

    internal fun guessLanguageFromFileName(fileName: String): String? {
        val extension = fileName.substringAfterLast('.', missingDelimiterValue = "").lowercase()
        if (extension.isEmpty() || extension == fileName.lowercase()) return null
        return when (extension) {
            "kt", "kts" -> "kotlin"
            "java" -> "java"
            "py", "pyw" -> "python"
            "js", "mjs", "cjs" -> "javascript"
            "ts", "mts", "cts" -> "typescript"
            "json" -> "json"
            "xml" -> "xml"
            "html", "htm" -> "html"
            "css" -> "css"
            "scss", "sass" -> "scss"
            "md", "markdown" -> "markdown"
            "rs" -> "rust"
            "go" -> "go"
            "c", "h" -> "c"
            "cpp", "cc", "cxx", "hpp", "hh" -> "cpp"
            "cs" -> "csharp"
            "swift" -> "swift"
            "rb" -> "ruby"
            "php" -> "php"
            "sh", "bash", "zsh" -> "bash"
            "sql" -> "sql"
            "yaml", "yml" -> "yaml"
            "toml" -> "toml"
            "dart" -> "dart"
            "lua" -> "lua"
            "r" -> "r"
            "scala", "sc" -> "scala"
            else -> null
        }
    }
}
