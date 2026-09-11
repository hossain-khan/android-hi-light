package dev.hossain.hilight.core.highlight.ui

import com.google.common.truth.Truth.assertThat
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.parser.MarkdownParser
import org.junit.Test

class StreamingMarkdownTest {
    @Suppress("DEPRECATION")
    private fun parseMarkdown(text: String): ASTNode {
        val flavour = GFMFlavourDescriptor()
        return MarkdownParser(flavour).buildMarkdownTreeFromString(text as CharSequence)
    }

    private fun findFirstCodeFence(node: ASTNode): ASTNode? {
        if (node.type == MarkdownElementTypes.CODE_FENCE) return node
        for (child in node.children) {
            val found = findFirstCodeFence(child)
            if (found != null) return found
        }
        return null
    }

    private fun findFirstCodeBlock(node: ASTNode): ASTNode? {
        if (node.type == MarkdownElementTypes.CODE_BLOCK) return node
        for (child in node.children) {
            val found = findFirstCodeBlock(child)
            if (found != null) return found
        }
        return null
    }

    @Test
    fun extractCodeFenceInfo_completeCodeFence_extractsLanguageAndCode() {
        val markdown =
            """
            Here is some code:
            ```kotlin
            val message = "Hello, world!"
            println(message)
            ```
            Trailing prose.
            """.trimIndent()

        val root = parseMarkdown(markdown)
        val fenceNode = findFirstCodeFence(root)
        assertThat(fenceNode).isNotNull()

        val (language, code) = extractCodeFenceInfo(markdown, fenceNode!!)
        assertThat(language).isEqualTo("kotlin")
        assertThat(code).isEqualTo("val message = \"Hello, world!\"\nprintln(message)")
    }

    @Test
    fun extractCodeFenceInfo_unclosedCodeFenceDuringStreaming_extractsPartialCode() {
        // While streaming, LLM has not emitted the closing ``` yet
        val markdown =
            """
            Here is the streaming code:
            ```python
            def compute_total(items):
                return sum(items)
            """.trimIndent()

        val root = parseMarkdown(markdown)
        val fenceNode = findFirstCodeFence(root)
        assertThat(fenceNode).isNotNull()

        val (language, code) = extractCodeFenceInfo(markdown, fenceNode!!)
        assertThat(language).isEqualTo("python")
        assertThat(code).isEqualTo("def compute_total(items):\n    return sum(items)")
    }

    @Test
    fun extractCodeFenceInfo_noLanguageSpecified_returnsEmptyLanguage() {
        val markdown =
            """
            ```
            plain text code block
            ```
            """.trimIndent()

        val root = parseMarkdown(markdown)
        val fenceNode = findFirstCodeFence(root)
        assertThat(fenceNode).isNotNull()

        val (language, code) = extractCodeFenceInfo(markdown, fenceNode!!)
        assertThat(language).isEmpty()
        assertThat(code).isEqualTo("plain text code block")
    }

    @Test
    fun extractCodeBlockInfo_indentedBlock_extractsRawCode() {
        val markdown =
            """
            Some intro text:

                val x = 42
                val y = x * 2

            Follow-up text.
            """.trimIndent()

        val root = parseMarkdown(markdown)
        val blockNode = findFirstCodeBlock(root)
        assertThat(blockNode).isNotNull()

        val code = extractCodeBlockInfo(markdown, blockNode!!)
        assertThat(code).contains("val x = 42")
        assertThat(code).contains("val y = x * 2")
    }
}
