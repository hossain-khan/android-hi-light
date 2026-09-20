package dev.hossain.hilight.feature.showcase.model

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
 * live demo code, copyable Compose usage recipe, and parameter references.
 */
data class ComposableApiRecipe(
    val id: ComposableRecipeId,
    val tagline: String,
    val description: String,
    val sampleCode: String,
    val sampleLanguage: String,
    val composeSnippet: String,
    val keyParameters: List<Pair<String, String>>,
)

object ComposableApiRecipes {
    const val GRADLE_DEPENDENCY_COORDINATE = "dev.hossain:compose-highlight:0.37.0"
    const val GRADLE_KOTLIN_DSL = "implementation(\"$GRADLE_DEPENDENCY_COORDINATE\")"

    val allRecipes: List<ComposableApiRecipe> =
        listOf(
            ComposableApiRecipe(
                id = ComposableRecipeId.SYNTAX_HIGHLIGHTED_CODE,
                tagline = "Static Code Block",
                description =
                    "High-performance syntax-highlighted code block component with optional line numbers, " +
                        "copy button, language badge, and custom themes.",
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
                    import dev.hossain.highlight.engine.HighlightTheme
                    import dev.hossain.highlight.ui.SyntaxHighlightedCode

                    @Composable
                    fun CodeSample() {
                        SyntaxHighlightedCode(
                            code = ""${'"'}
                                fun greet(name: String) = "Hello, ${'$'}name!"
                            ""${'"'}.trimIndent(),
                            language = "kotlin",
                            theme = HighlightTheme.dracula,
                            showLineNumbers = true,
                            showCopyButton = true,
                            onCopyClick = { code ->
                                // Handle clipboard copy or user notification
                            }
                        )
                    }
                    """.trimIndent(),
                keyParameters =
                    listOf(
                        "code" to "Raw source code string to highlight and render.",
                        "language" to "Target language identifier (e.g. \"kotlin\", \"python\", \"rust\").",
                        "theme" to "HighlightTheme palette (e.g. HighlightTheme.dracula).",
                        "showLineNumbers" to "Enables the gutter numbered line column.",
                        "scrollState" to "Hoisted ScrollState for horizontal panning.",
                    ),
            ),
            ComposableApiRecipe(
                id = ComposableRecipeId.STREAMING_SYNTAX_HIGHLIGHTED_CODE,
                tagline = "Progressive Token Streaming",
                description =
                    "Asynchronous syntax highlighter optimized for LLM token streams and live downloads. " +
                        "Uses smart debouncing to maintain smooth rendering during rapid token arrivals.",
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
                    import dev.hossain.highlight.engine.HighlightTheme
                    import dev.hossain.highlight.ui.StreamingSyntaxHighlightedCode
                    import dev.hossain.highlight.ui.StreamingSyntaxHighlightedCodeDefaults

                    @Composable
                    fun StreamingSample(streamedText: String) {
                        StreamingSyntaxHighlightedCode(
                            code = streamedText,
                            language = "python",
                            theme = HighlightTheme.tomorrowNight,
                            showLineNumbers = true,
                            debounceMs = StreamingSyntaxHighlightedCodeDefaults.DEBOUNCE_MS, // 50ms
                            minThrottleMs = StreamingSyntaxHighlightedCodeDefaults.MIN_THROTTLE_MS // 16ms
                        )
                    }
                    """.trimIndent(),
                keyParameters =
                    listOf(
                        "code" to "Accumulated streaming source code string.",
                        "debounceMs" to "Debounce delay (ms) before triggering the background syntax parser.",
                        "minThrottleMs" to "Minimum frame throttle delay between highlighting updates.",
                        "language" to "Target language identifier for syntax coloring.",
                        "theme" to "HighlightTheme palette instance.",
                    ),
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

                    import androidx.compose.foundation.layout.fillMaxWidth
                    import androidx.compose.runtime.Composable
                    import androidx.compose.runtime.getValue
                    import androidx.compose.runtime.mutableStateOf
                    import androidx.compose.runtime.remember
                    import androidx.compose.runtime.setValue
                    import androidx.compose.ui.Modifier
                    import androidx.compose.ui.text.input.TextFieldValue
                    import dev.hossain.highlight.engine.HighlightTheme
                    import dev.hossain.highlight.ui.ExperimentalHighlightApi
                    import dev.hossain.highlight.ui.SyntaxHighlightedTextEditor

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
                            theme = HighlightTheme.atomOneDark,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    """.trimIndent(),
                keyParameters =
                    listOf(
                        "value / onValueChange" to "Hoisted TextFieldValue representing editor text and selection.",
                        "language" to "Language used for real-time syntax coloring.",
                        "theme" to "HighlightTheme applied in real time to the text.",
                        "horizontalScrollState" to "Hoisted ScrollState enabling horizontal panning without soft wrap.",
                    ),
            ),
        )

    fun getRecipe(id: ComposableRecipeId): ComposableApiRecipe = allRecipes.firstOrNull { it.id == id } ?: allRecipes.first()
}
