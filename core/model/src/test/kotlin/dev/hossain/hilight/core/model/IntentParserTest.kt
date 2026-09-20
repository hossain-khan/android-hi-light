package dev.hossain.hilight.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class IntentParserTest {
    @Test
    fun parse_actionSendTextPlain_withoutSubject() {
        val result =
            IntentParser.parse(
                action = "android.intent.action.SEND",
                mimeType = "text/plain",
                text = "val x = 42",
                fileName = null,
                subject = null,
            )

        assertThat(result.source).isEqualTo(SnippetSource.SHARED)
        assertThat(result.title).isNull()
        assertThat(result.language).isNull()
        assertThat(result.code).isEqualTo("val x = 42")
    }

    @Test
    fun parse_actionSendTextPlain_withSubject() {
        val result =
            IntentParser.parse(
                action = "android.intent.action.SEND",
                mimeType = "text/plain",
                text = "println(\"Hello\")",
                fileName = null,
                subject = "Greeting Code",
            )

        assertThat(result.source).isEqualTo(SnippetSource.SHARED)
        assertThat(result.title).isEqualTo("Greeting Code")
        assertThat(result.language).isNull()
        assertThat(result.code).isEqualTo("println(\"Hello\")")
    }

    @Test
    fun parse_actionView_withRecognisedExtension() {
        val result =
            IntentParser.parse(
                action = "android.intent.action.VIEW",
                mimeType = "text/x-kotlin",
                text = "fun main() {}",
                fileName = "Main.kt",
                subject = null,
            )

        assertThat(result.source).isEqualTo(SnippetSource.FILE)
        assertThat(result.title).isEqualTo("Main.kt")
        assertThat(result.language).isEqualTo("kotlin")
        assertThat(result.code).isEqualTo("fun main() {}")
    }

    @Test
    fun parse_actionView_withUnknownExtension() {
        val result =
            IntentParser.parse(
                action = "android.intent.action.VIEW",
                mimeType = "application/octet-stream",
                text = "unknown format content",
                fileName = "sample.xyz",
                subject = null,
            )

        assertThat(result.source).isEqualTo(SnippetSource.FILE)
        assertThat(result.title).isEqualTo("sample.xyz")
        assertThat(result.language).isNull()
        assertThat(result.code).isEqualTo("unknown format content")
    }

    @Test
    fun parse_actionView_withNoExtension() {
        val result =
            IntentParser.parse(
                action = "android.intent.action.VIEW",
                mimeType = "text/plain",
                text = "License content",
                fileName = "LICENSE",
                subject = null,
            )

        assertThat(result.source).isEqualTo(SnippetSource.FILE)
        assertThat(result.title).isEqualTo("LICENSE")
        assertThat(result.language).isNull()
        assertThat(result.code).isEqualTo("License content")
    }

    @Test
    fun parse_emptyPayload() {
        val result =
            IntentParser.parse(
                action = "android.intent.action.SEND",
                mimeType = "text/plain",
                text = "",
                fileName = null,
                subject = "Empty",
            )

        assertThat(result.source).isEqualTo(SnippetSource.SHARED)
        assertThat(result.title).isEqualTo("Empty")
        assertThat(result.language).isNull()
        assertThat(result.code).isEmpty()
    }

    @Test
    fun parse_whitespaceOnlyPayload() {
        val result =
            IntentParser.parse(
                action = "android.intent.action.SEND",
                mimeType = "text/plain",
                text = "   \n\t  ",
                fileName = null,
                subject = null,
            )

        assertThat(result.source).isEqualTo(SnippetSource.SHARED)
        assertThat(result.title).isNull()
        assertThat(result.language).isNull()
        assertThat(result.code).isEqualTo("   \n\t  ")
    }

    @Test
    fun parse_subjectOverridesFileNameForTitle() {
        val result =
            IntentParser.parse(
                action = "android.intent.action.VIEW",
                mimeType = "text/x-python",
                text = "print('hi')",
                fileName = "script.py",
                subject = "Custom Title",
            )

        assertThat(result.source).isEqualTo(SnippetSource.FILE)
        assertThat(result.title).isEqualTo("Custom Title")
        assertThat(result.language).isEqualTo("python")
    }

    @Test
    fun parse_actionSend_fencedCodeBlock_extractsLanguageAndStripsFence() {
        val markdown =
            """
            Here is a snippet:
            ```kotlin
            fun hello() = "world"
            ```
            """.trimIndent()
        val result =
            IntentParser.parse(
                action = "android.intent.action.SEND",
                mimeType = "text/plain",
                text = markdown,
                fileName = null,
                subject = "Shared Code",
            )

        assertThat(result.code).isEqualTo("fun hello() = \"world\"")
        assertThat(result.language).isNull()
        assertThat(result.detectedLanguage).isEqualTo("kotlin")
    }

    @Test
    fun parse_actionSend_composeDsl_detectsKotlinLanguage() {
        val composeCode =
            """
            HighlightThemeProvider(
                lightHighlightTheme = rememberTomorrowLightTheme(),
            ) {
                var editorValue by remember { mutableStateOf("") }
            }
            """.trimIndent()
        val result =
            IntentParser.parse(
                action = "android.intent.action.SEND",
                mimeType = "text/plain",
                text = composeCode,
                fileName = null,
                subject = null,
            )

        assertThat(result.language).isNull()
        assertThat(result.detectedLanguage).isEqualTo("kotlin")
    }

    @Test
    fun parse_actionSend_ambiguousPlaintext_detectedLanguageIsNull() {
        val result =
            IntentParser.parse(
                action = "android.intent.action.SEND",
                mimeType = "text/plain",
                text = "Buy groceries today: milk, bread, eggs",
                fileName = null,
                subject = null,
            )

        assertThat(result.language).isNull()
        assertThat(result.detectedLanguage).isNull()
    }
}
