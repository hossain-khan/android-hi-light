package dev.hossain.hilight.feature.snippeteditor

import dev.hossain.hilight.core.highlight.detection.DetectionResult
import dev.hossain.hilight.core.highlight.detection.LanguageDetector
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

/**
 * Strategy interface for detecting programming languages from code content.
 */
fun interface CodeLanguageDetector {
    suspend fun detect(code: String): DetectionResult
}

/**
 * Default heuristic implementation of [CodeLanguageDetector].
 * Inspects code signatures and keywords to estimate language identity and confidence.
 */
@ContributesBinding(AppScope::class)
class DefaultCodeLanguageDetector : CodeLanguageDetector {
    override suspend fun detect(code: String): DetectionResult {
        val trimmed = code.trim()
        if (trimmed.isEmpty()) {
            return DetectionResult(language = null, confidence = 0.0f)
        }

        // Fast heuristic detection for common programming languages
        val detected =
            when {
                trimmed.startsWith("<!DOCTYPE html", ignoreCase = true) ||
                    (trimmed.contains("<html", ignoreCase = true) && trimmed.contains("</html>", ignoreCase = true)) -> {
                    "html"
                }

                (trimmed.startsWith("{") && trimmed.endsWith("}")) ||
                    (trimmed.startsWith("[") && trimmed.endsWith("]")) -> {
                    "json"
                }

                trimmed.contains("package ") || trimmed.contains("fun ") ||
                    trimmed.contains("val ") || trimmed.contains("var ") ||
                    trimmed.contains("data class ") || trimmed.contains("@Composable") ||
                    trimmed.contains("by remember") || trimmed.contains("remember {") ||
                    trimmed.contains("HighlightThemeProvider") -> {
                    "kotlin"
                }

                trimmed.contains("def ") || trimmed.contains("import ") ||
                    trimmed.contains("__name__ == '__main__'") -> {
                    "python"
                }

                trimmed.contains("fn main()") || trimmed.contains("let mut ") ||
                    trimmed.contains("pub fn ") -> {
                    "rust"
                }

                trimmed.contains("func ") || trimmed.contains("package main") -> {
                    "go"
                }

                trimmed.contains("SELECT ", ignoreCase = true) &&
                    (trimmed.contains("FROM ", ignoreCase = true) || trimmed.contains("WHERE ", ignoreCase = true)) -> {
                    "sql"
                }

                trimmed.startsWith("#!/bin/bash") || trimmed.startsWith("#!/bin/sh") -> {
                    "bash"
                }

                trimmed.contains("public class ") || trimmed.contains("public static void main") -> {
                    "java"
                }

                trimmed.contains("import SwiftUI") ||
                    (trimmed.contains("func ") && trimmed.contains("var body: some View")) -> {
                    "swift"
                }

                trimmed.contains("console.log(") || trimmed.contains("const ") || trimmed.contains("function ") -> {
                    "javascript"
                }

                else -> {
                    null
                }
            }

        return if (detected != null && trimmed.length >= 10) {
            DetectionResult(language = detected, confidence = 0.85f)
        } else {
            // Low confidence: falls below CONFIDENCE_THRESHOLD (0.50f)
            DetectionResult(language = null, confidence = 0.20f)
        }
    }
}
