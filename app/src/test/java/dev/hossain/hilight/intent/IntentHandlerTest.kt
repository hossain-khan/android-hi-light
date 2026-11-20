package dev.hossain.hilight.intent

import android.content.Intent
import dev.hossain.hilight.core.testing.FakeSnippetRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayInputStream

@RunWith(RobolectricTestRunner::class)
class IntentHandlerTest {
    @Test
    fun readInputStreamContent_success() {
        val content = "fun helloWorld() = println(\"Snippet\")"
        val stream = ByteArrayInputStream(content.toByteArray(Charsets.UTF_8))

        val result = IntentHandler.readInputStreamContent(stream)

        assertTrue(result is IntentHandler.ReadFileResult.Success)
        assertEquals(content, (result as IntentHandler.ReadFileResult.Success).content)
    }

    @Test
    fun readInputStreamContent_exceedsMaxSize_returnsTooLarge() {
        val largeContent = "a".repeat(1024)
        val stream = ByteArrayInputStream(largeContent.toByteArray(Charsets.UTF_8))

        val result = IntentHandler.readInputStreamContent(stream, maxBytes = 512)

        assertTrue(result is IntentHandler.ReadFileResult.TooLarge)
    }

    @Test
    fun readInputStreamContent_invalidEncoding_returnsInvalidEncoding() {
        // 0xFF and 0xFE are invalid in standalone UTF-8 stream
        val invalidBytes = byteArrayOf(0xFF.toByte(), 0xFE.toByte(), 0x80.toByte())
        val stream = ByteArrayInputStream(invalidBytes)

        val result = IntentHandler.readInputStreamContent(stream)

        assertTrue(result is IntentHandler.ReadFileResult.InvalidEncoding)
    }

    @Test
    fun handleSend_createsSnippetAndReturnsSuccess() =
        runTest {
            val repository = FakeSnippetRepository()
            val intent =
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "val x = 42")
                    putExtra(Intent.EXTRA_SUBJECT, "Shared Code")
                }

            val result = IntentHandler.handleSend(intent, repository)

            assertTrue(result is IntentHandler.IntentResult.Success)
            val id = (result as IntentHandler.IntentResult.Success).snippetId
            val saved = repository.getSnippetSync(id)
            assertNotNull(saved)
            assertEquals("val x = 42", saved!!.code)
            assertEquals("Shared Code", saved.title)
            assertFalse(saved.isSaved)
        }

    @Test
    fun handleSend_blankCode_returnsIgnored() =
        runTest {
            val repository = FakeSnippetRepository()
            val intent =
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "   ")
                }

            val result = IntentHandler.handleSend(intent, repository)

            assertEquals(IntentHandler.IntentResult.Ignored, result)
        }
}
