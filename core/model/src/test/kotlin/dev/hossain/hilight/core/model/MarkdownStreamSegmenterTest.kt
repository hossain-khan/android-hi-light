package dev.hossain.hilight.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MarkdownStreamSegmenterTest {
    @Test
    fun parse_emptyOrBlank_returnsEmptyList() {
        assertThat(MarkdownStreamSegmenter.parse("")).isEmpty()
        assertThat(MarkdownStreamSegmenter.parse("   \n\n  ")).isEmpty()
    }

    @Test
    fun parse_pureProse_returnsSingleProseSegment() {
        val markdown = "This is a simple text response without any code."
        val segments = MarkdownStreamSegmenter.parse(markdown)

        assertThat(segments).containsExactly(
            ChatSegment.Prose("This is a simple text response without any code."),
        )
    }

    @Test
    fun parse_completedCodeBlock_returnsProseAndCode() {
        val markdown =
            """
            Here is Kotlin:
            ```kotlin
            fun hello() {
                println("World")
            }
            ```
            That's all!
            """.trimIndent()

        val segments = MarkdownStreamSegmenter.parse(markdown)

        assertThat(segments).hasSize(3)
        assertThat(segments[0]).isEqualTo(ChatSegment.Prose("Here is Kotlin:"))
        assertThat(segments[1]).isEqualTo(
            ChatSegment.Code(
                language = "kotlin",
                code = "fun hello() {\n    println(\"World\")\n}",
                isComplete = true,
            ),
        )
        assertThat(segments[2]).isEqualTo(ChatSegment.Prose("That's all!"))
    }

    @Test
    fun parse_unterminatedCodeBlock_returnsCodeWithIsCompleteFalse() {
        val markdown =
            """
            Writing code now:
            ```python
            def compute(x):
                return x * 2
            """.trimIndent()

        val segments = MarkdownStreamSegmenter.parse(markdown)

        assertThat(segments).hasSize(2)
        assertThat(segments[0]).isEqualTo(ChatSegment.Prose("Writing code now:"))
        assertThat(segments[1]).isEqualTo(
            ChatSegment.Code(
                language = "python",
                code = "def compute(x):\n    return x * 2",
                isComplete = false,
            ),
        )
    }

    @Test
    fun parse_multipleCodeBlocks_segmentsCorrectly() {
        val markdown =
            """
            First:
            ```json
            {"key": "value"}
            ```
            Second:
            ```sql
            SELECT * FROM snippets;
            ```
            """.trimIndent()

        val segments = MarkdownStreamSegmenter.parse(markdown)

        assertThat(segments).hasSize(4)
        assertThat(segments[0]).isEqualTo(ChatSegment.Prose("First:"))
        assertThat(segments[1]).isEqualTo(
            ChatSegment.Code(language = "json", code = "{\"key\": \"value\"}", isComplete = true),
        )
        assertThat(segments[2]).isEqualTo(ChatSegment.Prose("Second:"))
        assertThat(segments[3]).isEqualTo(
            ChatSegment.Code(language = "sql", code = "SELECT * FROM snippets;", isComplete = true),
        )
    }

    @Test
    fun parse_codeBlockWithoutLanguageTag_hasNullLanguage() {
        val markdown =
            """
            ```
            generic code
            ```
            """.trimIndent()

        val segments = MarkdownStreamSegmenter.parse(markdown)

        assertThat(segments).containsExactly(
            ChatSegment.Code(language = null, code = "generic code", isComplete = true),
        )
    }

    @Test
    fun parse_inlineBackticksInProse_staysInProse() {
        val markdown = "You can use `val x = 1` inside Kotlin functions."
        val segments = MarkdownStreamSegmenter.parse(markdown)

        assertThat(segments).containsExactly(
            ChatSegment.Prose("You can use `val x = 1` inside Kotlin functions."),
        )
    }
}
