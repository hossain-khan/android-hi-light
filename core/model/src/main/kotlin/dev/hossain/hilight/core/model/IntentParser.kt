package dev.hossain.hilight.core.model

object IntentParser {
    private val CODE_FENCE_REGEX = Regex("""```([a-zA-Z0-9_+#.-]+)?\s*\n([\s\S]*?)```""")

    fun parse(
        action: String?,
        mimeType: String?,
        text: String?,
        fileName: String? = null,
        subject: String? = null,
    ): SnippetDraft {
        val rawText = text.orEmpty()
        val source =
            when (action) {
                "android.intent.action.VIEW", "ACTION_VIEW" -> SnippetSource.FILE
                "android.intent.action.SEND", "ACTION_SEND" -> SnippetSource.SHARED
                else -> SnippetSource.AUTHORED
            }
        val fileLanguage = fileName?.let { guessLanguageFromFileName(it) }
        val title = subject?.takeIf { it.isNotBlank() } ?: fileName

        val fenceMatch = if (fileLanguage == null) CODE_FENCE_REGEX.find(rawText) else null
        val code = if (fenceMatch != null) fenceMatch.groupValues[2].trimEnd() else rawText
        val fenceLanguage =
            fenceMatch
                ?.groupValues
                ?.getOrNull(1)
                ?.trim()
                ?.lowercase()
                ?.takeIf { it.isNotEmpty() }

        val detectedLanguage = fenceLanguage ?: (if (fileLanguage == null) guessLanguageFromContent(code) else null)

        return SnippetDraft(
            code = code,
            title = title,
            language = fileLanguage,
            detectedLanguage = detectedLanguage,
            source = source,
            sourceUrl = null,
        )
    }

    internal fun guessLanguageFromContent(code: String): String? {
        val trimmed = code.trim()
        if (trimmed.length < 5) return null

        return when {
            trimmed.startsWith("<!DOCTYPE html", ignoreCase = true) ||
                (trimmed.contains("<html", ignoreCase = true) && trimmed.contains("</html>", ignoreCase = true)) -> "html"

            (trimmed.startsWith("{") && trimmed.endsWith("}") && trimmed.contains("\"")) ||
                (trimmed.startsWith("[") && trimmed.endsWith("]") && trimmed.contains("\"")) -> "json"

            trimmed.startsWith("<?xml") -> "xml"

            trimmed.contains("package ") || trimmed.contains("fun ") ||
                trimmed.contains("val ") || trimmed.contains("var ") ||
                trimmed.contains("data class ") || trimmed.contains("@Composable") ||
                trimmed.contains("by remember") || trimmed.contains("remember {") ||
                trimmed.contains("HighlightThemeProvider") -> "kotlin"

            trimmed.contains("def ") || trimmed.contains("__name__ == '__main__'") ||
                trimmed.contains("import numpy") || trimmed.contains("import pandas") -> "python"

            trimmed.contains("fn main()") || trimmed.contains("pub fn ") ||
                trimmed.contains("let mut ") || trimmed.contains("impl ") -> "rust"

            trimmed.contains("import SwiftUI") || trimmed.contains("import Foundation") ||
                (trimmed.contains("func ") && trimmed.contains("var body: some View")) -> "swift"

            trimmed.contains("public class ") || trimmed.contains("public static void main") ||
                trimmed.contains("System.out.println") -> "java"

            trimmed.contains("console.log(") || trimmed.contains("const ") ||
                trimmed.contains("function ") || trimmed.contains("export default") -> "javascript"

            trimmed.contains("SELECT ", ignoreCase = true) &&
                (trimmed.contains("FROM ", ignoreCase = true) || trimmed.contains("WHERE ", ignoreCase = true)) -> "sql"

            trimmed.startsWith("#!/bin/bash") || trimmed.startsWith("#!/bin/sh") -> "bash"

            else -> null
        }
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
