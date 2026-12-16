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
}
