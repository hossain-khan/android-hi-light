package dev.hossain.hilight.work

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SnippetMetadataParserTest {
    @Test
    fun parse_validJson_returnsSanitizedTitleAndTags() {
        val raw = """{"title": "File I/O Custom Error Handling", "tags": ["error-handling", "file_io", "rust", "ai-chat"]}"""

        val parsed = SnippetMetadataParser.parse(raw, language = "rust")

        assertEquals("File I/O Custom Error Handling", parsed.title)
        assertEquals(listOf("error-handling", "file-io"), parsed.tags)
    }

    @Test
    fun parse_markdownFencedJson_extractsJsonCorrectly() {
        val raw =
            """
            Here is the metadata:
            ```json
            {
              "title": "  Coroutine Repository Pattern\n",
              "tags": ["#Coroutines", "Async Flow", "kotlin", "coroutines"]
            }
            ```
            """.trimIndent()

        val parsed = SnippetMetadataParser.parse(raw, language = "kotlin")

        assertEquals("Coroutine Repository Pattern", parsed.title)
        assertEquals(listOf("coroutines", "async-flow"), parsed.tags)
    }

    @Test
    fun parse_malformedResponse_returnsEmptyResult() {
        val parsed = SnippetMetadataParser.parse("not json at all", language = "kotlin")

        assertNull(parsed.title)
        assertTrue(parsed.tags.isEmpty())
    }
}
