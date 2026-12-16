package dev.hossain.hilight.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ChatThreadTest {
    @Test
    fun deriveThreadTitle_shortPrompt_returnsTrimmedText() {
        assertThat(deriveThreadTitle("  Explain Kotlin coroutines  "))
            .isEqualTo("Explain Kotlin coroutines")
    }

    @Test
    fun deriveThreadTitle_blankPrompt_returnsDefaultTitle() {
        assertThat(deriveThreadTitle("   \n\t  ")).isEqualTo(DEFAULT_CHAT_THREAD_TITLE)
    }

    @Test
    fun deriveThreadTitle_stripsLeadingMarkdownAndCollapsesSpaces() {
        val prompt = "##   How   does   Rust   borrowing work?\nMore details on line 2"
        assertThat(deriveThreadTitle(prompt)).isEqualTo("How does Rust borrowing work?")
    }

    @Test
    fun deriveThreadTitle_longPrompt_truncatesWithEllipsis() {
        val longPrompt = "Explain how Jetpack Compose remembers state across recompositions and configuration changes"
        val result = deriveThreadTitle(longPrompt, maxLength = 30)
        assertThat(result.length).isAtMost(30)
        assertThat(result).endsWith("...")
    }

    @Test
    fun formatThreadAsMarkdown_includesTitleLanguageAndAlternatingMessages() {
        val markdown =
            formatThreadAsMarkdown(
                title = "Kotlin Flows",
                language = "kotlin",
                messages =
                    listOf(
                        ChatMessage("1", ChatRole.USER, "How do I create a Flow?"),
                        ChatMessage("2", ChatRole.ASSISTANT, "Use `flow`:\n```kotlin\nflow { emit(1) }\n```"),
                    ),
            )

        assertThat(markdown).contains("# Kotlin Flows")
        assertThat(markdown).contains("> Language: `kotlin`")
        assertThat(markdown).contains("## You\n\nHow do I create a Flow?")
        assertThat(markdown).contains("## Assistant\n\nUse `flow`:\n```kotlin\nflow { emit(1) }\n```")
    }

    @Test
    fun formatThreadAsMarkdown_omitsLanguageWhenNull() {
        val markdown =
            formatThreadAsMarkdown(
                title = "General Question",
                language = null,
                messages = emptyList(),
            )

        assertThat(markdown).isEqualTo("# General Question\n")
    }
}
