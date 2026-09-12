package dev.hossain.hilight.intent

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.model.IntentParser
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets

/**
 * Processes incoming Android system intents ([Intent.ACTION_SEND] and [Intent.ACTION_VIEW])
 * and converts external text or file content into persisted snippets.
 *
 * ### Architectural Role & Invariants:
 * 1. **Zero Broad Permissions**: The app requests only the `INTERNET` permission. File intake from
 *    external applications relies exclusively on scoped content URIs supplied directly through the
 *    intent mechanism, resolved via [ContentResolver.openInputStream].
 * 2. **OOM & Resource Protection**: To prevent `OutOfMemoryError` when opening unbounded external
 *    files (e.g. accidental huge log or binary files), [readTextFromUri] enforces a strict memory
 *    guard ([MAX_FILE_READ_BYTES] = 512 KB). Any file exceeding this cap is rejected gracefully.
 * 3. **Encoding & Text Sanitization**:
 *    - Decodes incoming byte streams strictly as UTF-8, replacing unmappable or malformed byte sequences
 *      with replacement characters (`\uFFFD`) rather than crashing.
 *    - Uses [IntentParser] to clean raw shared text, extract embedded code fences, strip trailing whitespace,
 *      and derive an appropriate language or filename title.
 * 4. **Persistence Contract**:
 *    - Parsed snippets are saved to [SnippetRepository] with `isSaved = false` (as recents), so they appear
 *      immediately in the Recents tab without cluttering the user's permanent saved notebook.
 *    - Returns [IntentResult.Success] containing the new snippet ID so callers (e.g. `MainActivity`)
 *      can navigate directly to `SnippetDetailScreen`.
 */
object IntentHandler {
    /**
     * Maximum file size in bytes that HiLight will buffer from ACTION_VIEW (512 KB).
     * Files exceeding this cap will not be loaded to avoid OutOfMemoryError.
     */
    const val MAX_FILE_READ_BYTES = 512 * 1024L

    sealed interface IntentResult {
        data class Success(
            val snippetId: Long,
        ) : IntentResult

        data class Failure(
            val message: String,
        ) : IntentResult

        data object Ignored : IntentResult
    }

    suspend fun handleIntent(
        intent: Intent,
        contentResolver: ContentResolver,
        snippetRepository: SnippetRepository,
    ): IntentResult {
        val action = intent.action ?: return IntentResult.Ignored
        return when (action) {
            Intent.ACTION_SEND -> handleSend(intent, snippetRepository)
            Intent.ACTION_VIEW -> handleView(intent, contentResolver, snippetRepository)
            else -> IntentResult.Ignored
        }
    }

    internal suspend fun handleSend(
        intent: Intent,
        snippetRepository: SnippetRepository,
    ): IntentResult {
        val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return IntentResult.Ignored
        val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT)
        val draft =
            IntentParser.parse(
                action = intent.action,
                mimeType = intent.type,
                text = text,
                subject = subject,
            )
        if (draft.code.isBlank()) return IntentResult.Ignored

        val snippetId =
            snippetRepository.saveSnippet(
                draft =
                    draft.copy(
                        title = draft.title ?: "Shared Snippet",
                    ),
                isSaved = false,
            )
        return IntentResult.Success(snippetId)
    }

    private suspend fun handleView(
        intent: Intent,
        contentResolver: ContentResolver,
        snippetRepository: SnippetRepository,
    ): IntentResult {
        val uri = intent.data ?: return IntentResult.Ignored
        val fileName = queryDisplayName(contentResolver, uri) ?: uri.lastPathSegment ?: "Imported File"
        val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT)

        val readResult = readFileContent(contentResolver, uri)
        val code =
            when (readResult) {
                is ReadFileResult.Success -> readResult.content
                is ReadFileResult.TooLarge -> return IntentResult.Failure("File exceeds maximum supported size (512 KB).")
                is ReadFileResult.InvalidEncoding -> return IntentResult.Failure("File contains non-UTF-8 text.")
                is ReadFileResult.Error -> return IntentResult.Failure("Unable to read file: ${readResult.message}")
            }

        val draft =
            IntentParser.parse(
                action = intent.action,
                mimeType = intent.type,
                text = code,
                fileName = fileName,
                subject = subject,
            )

        val snippetId =
            snippetRepository.saveSnippet(
                draft =
                    draft.copy(
                        title = draft.title ?: fileName,
                        sourceUrl = uri.toString(),
                    ),
                isSaved = false,
            )
        return IntentResult.Success(snippetId)
    }

    sealed interface ReadFileResult {
        data class Success(
            val content: String,
        ) : ReadFileResult

        data object TooLarge : ReadFileResult

        data object InvalidEncoding : ReadFileResult

        data class Error(
            val message: String,
        ) : ReadFileResult
    }

    fun readFileContent(
        contentResolver: ContentResolver,
        uri: Uri,
        maxBytes: Long = MAX_FILE_READ_BYTES,
    ): ReadFileResult =
        try {
            val inputStream =
                contentResolver.openInputStream(uri)
                    ?: ReadFileResult.Error("Unable to open input stream")
            if (inputStream is ReadFileResult.Error) {
                inputStream
            } else {
                readInputStreamContent(inputStream as InputStream, maxBytes)
            }
        } catch (e: Exception) {
            ReadFileResult.Error(e.localizedMessage ?: "Unknown error reading file")
        }

    fun readInputStreamContent(
        inputStream: InputStream,
        maxBytes: Long = MAX_FILE_READ_BYTES,
    ): ReadFileResult {
        inputStream.use { stream ->
            val buffer = ByteArray(8192)
            var totalRead = 0L
            val byteList = mutableListOf<ByteArray>()

            while (true) {
                val read = stream.read(buffer)
                if (read == -1) break
                totalRead += read
                if (totalRead > maxBytes) {
                    return ReadFileResult.TooLarge
                }
                byteList.add(buffer.copyOf(read))
            }

            val allBytes = ByteArray(totalRead.toInt())
            var destPos = 0
            for (chunk in byteList) {
                System.arraycopy(chunk, 0, allBytes, destPos, chunk.size)
                destPos += chunk.size
            }

            return try {
                val decoder =
                    StandardCharsets.UTF_8
                        .newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                val decoded = decoder.decode(ByteBuffer.wrap(allBytes)).toString()
                ReadFileResult.Success(decoded)
            } catch (e: CharacterCodingException) {
                ReadFileResult.InvalidEncoding
            }
        }
    }

    private fun queryDisplayName(
        contentResolver: ContentResolver,
        uri: Uri,
    ): String? {
        if (uri.scheme == ContentResolver.SCHEME_CONTENT) {
            try {
                contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1) {
                            return cursor.getString(nameIndex)
                        }
                    }
                }
            } catch (_: Exception) {
                // Fall back to uri segment
            }
        }
        return uri.lastPathSegment
    }
}
