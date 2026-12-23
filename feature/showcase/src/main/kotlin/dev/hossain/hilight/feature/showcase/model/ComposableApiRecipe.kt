package dev.hossain.hilight.feature.showcase.model

import dev.hossain.hilight.core.highlight.ComposeHighlightInfo

/**
 * Identifies the three public composables in `dev.hossain:compose-highlight`.
 */
enum class ComposableRecipeId(
    val label: String,
    val composableName: String,
) {
    SYNTAX_HIGHLIGHTED_CODE(
        label = "Code Block",
        composableName = "SyntaxHighlightedCode",
    ),
    STREAMING_SYNTAX_HIGHLIGHTED_CODE(
        label = "Streaming",
        composableName = "StreamingSyntaxHighlightedCode",
    ),
    SYNTAX_HIGHLIGHTED_TEXT_EDITOR(
        label = "Live Editor",
        composableName = "SyntaxHighlightedTextEditor",
    ),
}

/**
 * Data model for displaying a public composable recipe, including overview,
 * live demo code, copyable Compose usage recipe, parameter references, and documentation URL.
 */
data class ComposableApiRecipe(
    val id: ComposableRecipeId,
    val tagline: String,
    val description: String,
    val sampleCode: String,
    val sampleLanguage: String,
    val composeSnippet: String,
    val keyParameters: List<Pair<String, String>>,
    val docsUrl: String,
)

object ComposableApiRecipes {
    val GRADLE_DEPENDENCY_COORDINATE: String = ComposeHighlightInfo.GRADLE_COORDINATE
    val GRADLE_KOTLIN_DSL: String = "implementation(\"$GRADLE_DEPENDENCY_COORDINATE\")"

    val allRecipes: List<ComposableApiRecipe> =
        listOf(
            ComposableApiRecipe(
                id = ComposableRecipeId.SYNTAX_HIGHLIGHTED_CODE,
                tagline = "Static Code Block",
                description =
                    "High-performance syntax-highlighted code block component with optional line numbers, " +
                        "custom action slots, language badge, and custom themes.",
                sampleCode =
                    """
                    fun fibonacci(n: Int): Int =
                        if (n <= 1) n else fibonacci(n - 1) + fibonacci(n - 2)

                    fun main() {
                        val sequence = (0..10).map(::fibonacci)
                        println("Fibonacci: ${'$'}sequence")
                    }
                    """.trimIndent(),
                sampleLanguage = "kotlin",
                composeSnippet =
                    """
                    // In build.gradle.kts:
                    // implementation("$GRADLE_DEPENDENCY_COORDINATE")

                    import androidx.compose.runtime.Composable
                    import dev.hossain.highlight.ui.CodeBlockStyle
                    import dev.hossain.highlight.ui.LineNumberStyle
                    import dev.hossain.highlight.ui.SyntaxHighlightedCode
                    import dev.hossain.highlight.ui.SyntaxHighlightedCodeDefaults
                    import dev.hossain.highlight.ui.rememberDraculaDarkTheme

                    @Composable
                    fun CodeSample() {
                        SyntaxHighlightedCode(
                            code = ""${'"'}
                                fun greet(name: String) = "Hello, ${'$'}name!"
                            ""${'"'}.trimIndent(),
                            language = "kotlin",
                            theme = rememberDraculaDarkTheme(),
                            style = CodeBlockStyle(lineNumbers = LineNumberStyle.Default),
                            actions = { onCopy ->
                                SyntaxHighlightedCodeDefaults.CopyButton(onClick = onCopy)
                            }
                        )
                    }
                    """.trimIndent(),
                keyParameters =
                    listOf(
                        "code" to "Raw source code string to highlight and render.",
                        "language" to "Target language identifier (e.g. \"kotlin\", \"python\", \"rust\").",
                        "theme" to "Active theme from remember*Theme() or LocalHighlightTheme.current.",
                        "style" to "Visual style (CodeBlockStyle) - shape, padding, typography, and lineNumbers (LineNumberStyle?).",
                        "lineConfig" to "Line range windowing (lineRange), startLine offset, and per-line LineDecoration tints.",
                        "gutterContent" to "Optional per-line composable slot receiving GutterLineInfo for custom gutter markers.",
                        "scrollState" to "Hoisted ScrollState for horizontal scrolling (defaults to rememberScrollState()).",
                        "languageLabel" to "Custom composable slot for the language badge, or null to hide.",
                        "actions" to "Trailing action buttons slot with RowScope and pre-wired onCopy lambda, or null to hide.",
                        "header" to "Coarse-grained slot to replace the entire header chrome, or null for headerless mode.",
                        "onCopyClick" to "Optional callback invoked on copy to show a Snackbar or Toast.",
                        "placeholder" to "Optional composable rendered while highlighting is in progress (defaults to plain code).",
                    ),
                docsUrl = "https://hossain-khan.github.io/android-compose-highlight/reference/syntax-highlighted-code/",
            ),
            ComposableApiRecipe(
                id = ComposableRecipeId.STREAMING_SYNTAX_HIGHLIGHTED_CODE,
                tagline = "Progressive Token Streaming",
                description =
                    "Asynchronous syntax highlighter optimized for LLM token streams and live downloads. " +
                        "Uses smart debouncing and newline-triggered progressive styling during rapid token arrivals.",
                sampleCode =
                    """
                    async def fetch_user(user_id: int) -> dict[str, str]:
                        async with httpx.AsyncClient() as client:
                            response = await client.get(f"/users/{user_id}")
                            return response.json()
                    """.trimIndent(),
                sampleLanguage = "python",
                composeSnippet =
                    """
                    // In build.gradle.kts:
                    // implementation("$GRADLE_DEPENDENCY_COORDINATE")

                    import androidx.compose.runtime.Composable
                    import dev.hossain.highlight.ui.CodeBlockStyle
                    import dev.hossain.highlight.ui.ExperimentalHighlightApi
                    import dev.hossain.highlight.ui.LineNumberStyle
                    import dev.hossain.highlight.ui.StreamingSyntaxHighlightedCode
                    import dev.hossain.highlight.ui.StreamingSyntaxHighlightedCodeDefaults
                    import dev.hossain.highlight.ui.rememberTomorrowNightTheme

                    @OptIn(ExperimentalHighlightApi::class)
                    @Composable
                    fun StreamingSample(streamedText: String) {
                        StreamingSyntaxHighlightedCode(
                            code = streamedText,
                            language = "python",
                            theme = rememberTomorrowNightTheme(),
                            style = CodeBlockStyle(lineNumbers = LineNumberStyle.Default),
                            debounceMs = StreamingSyntaxHighlightedCodeDefaults.DEBOUNCE_MS, // 200 ms idle debounce
                            minThrottleMs = StreamingSyntaxHighlightedCodeDefaults.MIN_THROTTLE_MS // 150 ms throttle
                        )
                    }
                    """.trimIndent(),
                keyParameters =
                    listOf(
                        "code" to "Accumulated streaming source code string (grows dynamically as tokens arrive).",
                        "language" to "Target language identifier for syntax coloring.",
                        "theme" to "Active HighlightTheme (defaults to LocalHighlightTheme.current).",
                        "style" to
                            "Visual style configuration (CodeBlockStyle) for layout, shape, padding, and lineNumbers (LineNumberStyle?).",
                        "lineConfig" to "Line range windowing (lineRange), startLine offset, and per-line LineDecoration tints.",
                        "gutterContent" to "Optional per-line composable slot receiving GutterLineInfo for custom gutter markers.",
                        "debounceMs" to "Delay (ms) after last token before triggering idle highlighting (defaults to 200 ms).",
                        "triggerOnNewline" to "Progressively styles completed lines as newlines arrive (defaults to true).",
                        "minThrottleMs" to "Minimum interval (ms) between consecutive newline highlight runs (defaults to 150 ms).",
                        "scrollState" to "Hoisted horizontal ScrollState preserving read position during streaming.",
                        "languageLabel" to "Custom composable slot for the language badge, or null to hide.",
                        "actions" to "Trailing action buttons slot with RowScope and pre-wired onCopy lambda, or null to hide.",
                        "header" to "Coarse-grained slot to replace the entire header chrome, or null for headerless mode.",
                        "onCopyClick" to "Optional callback invoked on copy to show custom feedback.",
                    ),
                docsUrl = "https://hossain-khan.github.io/android-compose-highlight/reference/streaming-syntax-highlighted-code/",
            ),
            ComposableApiRecipe(
                id = ComposableRecipeId.SYNTAX_HIGHLIGHTED_TEXT_EDITOR,
                tagline = "Interactive Code Editor",
                description =
                    "Real-time syntax-highlighted text input field built on BasicTextField. " +
                        "Debounces highlighting during typing to preserve 60/120 FPS cursor responsiveness.",
                sampleCode =
                    """
                    // Type or edit Kotlin code here:
                    fun calculateDiscount(price: Double, percent: Int): Double {
                        require(percent in 0..100) { "Invalid percent" }
                        return price * (1.0 - percent / 100.0)
                    }
                    """.trimIndent(),
                sampleLanguage = "kotlin",
                composeSnippet =
                    """
                    // In build.gradle.kts:
                    // implementation("$GRADLE_DEPENDENCY_COORDINATE")

                    import androidx.compose.foundation.layout.PaddingValues
                    import androidx.compose.foundation.layout.fillMaxWidth
                    import androidx.compose.runtime.Composable
                    import androidx.compose.runtime.getValue
                    import androidx.compose.runtime.mutableStateOf
                    import androidx.compose.runtime.remember
                    import androidx.compose.runtime.setValue
                    import androidx.compose.ui.Modifier
                    import androidx.compose.ui.text.input.TextFieldValue
                    import androidx.compose.ui.unit.dp
                    import dev.hossain.highlight.ui.ExperimentalHighlightApi
                    import dev.hossain.highlight.ui.SyntaxHighlightedTextEditor
                    import dev.hossain.highlight.ui.rememberAtomOneDarkTheme

                    @OptIn(ExperimentalHighlightApi::class)
                    @Composable
                    fun EditorSample() {
                        var codeValue by remember {
                            mutableStateOf(
                                TextFieldValue(
                                    ""${'"'}
                                    fun main() {
                                        println("Hello, compose-highlight!")
                                    }
                                    ""${'"'}.trimIndent()
                                )
                            )
                        }

                        SyntaxHighlightedTextEditor(
                            value = codeValue,
                            onValueChange = { codeValue = it },
                            language = "kotlin",
                            theme = rememberAtomOneDarkTheme(),
                            contentPadding = PaddingValues(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    """.trimIndent(),
                keyParameters =
                    listOf(
                        "value / onValueChange" to "Hoisted TextFieldValue representing editor text and cursor selection.",
                        "language" to "Language identifier used for real-time syntax coloring.",
                        "theme" to "Active HighlightTheme (defaults to LocalHighlightTheme.current).",
                        "debounceMs" to "Typing pause (ms) before triggering the background highlight run (defaults to 150 ms).",
                        "contentPadding" to "Inner padding between background edge and text (defaults to 0.dp).",
                        "horizontalScrollState" to
                            "Hoisted ScrollState. Passing rememberScrollState() disables soft-wrap and enables horizontal panning.",
                        "verticalScrollState" to "Hoisted ScrollState for vertical scrolling, or null for unconstrained scrolling.",
                        "keyboardOptions" to "Defaults to CodeKeyboardOptions (autocorrect off, autocapitalization off, ASCII keyboard).",
                        "indentation" to "Indentation string inserted when Tab is pressed (defaults to 4 spaces).",
                        "autoIndentEnabled" to "Automatically copies leading indentation of previous line on newline (defaults to true).",
                        "tabKeyInterceptionEnabled" to
                            "Intercepts Tab key to insert spaces instead of shifting view focus (defaults to true).",
                        "escapeKeyClearsFocus" to
                            "Pressing Escape clears focus to prevent keyboard navigation focus traps (defaults to true).",
                    ),
                docsUrl = "https://hossain-khan.github.io/android-compose-highlight/reference/syntax-highlighted-text-editor/",
            ),
        )

    fun getRecipe(id: ComposableRecipeId): ComposableApiRecipe = allRecipes.firstOrNull { it.id == id } ?: allRecipes.first()
}
