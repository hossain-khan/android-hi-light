package dev.hossain.hilight.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.datastore.ChatSettingsRepository
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.Tag
import dev.hossain.hilight.core.network.ChatApiException
import dev.hossain.hilight.core.network.ChatStreamingClient
import dev.hossain.hilight.core.network.model.CloudflareChatRequest
import dev.hossain.hilight.di.AppWorkerFactory
import dev.hossain.hilight.di.WorkerKey
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException

/**
 * Background [CoroutineWorker] that uses the included Cloudflare Workers AI endpoint to
 * generate a descriptive title and topic tags for snippets saved from AI Chat.
 *
 * Non-Cloudflare / BYOK providers are intentionally skipped so we never spend or waste
 * the user's paid API tokens just to generate a snippet title and tags.
 */
@AssistedInject
class EnrichSnippetMetadataWorker(
    context: Context,
    @Assisted params: WorkerParameters,
    private val chatSettingsRepository: ChatSettingsRepository,
    private val snippetRepository: SnippetRepository,
    private val chatStreamingClient: ChatStreamingClient,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val snippetId = inputData.getLong(KEY_SNIPPET_ID, -1L)
        if (snippetId <= 0L) return Result.failure()

        val initialTitle = inputData.getString(KEY_INITIAL_TITLE)
        val chatSettings = chatSettingsRepository.settings.first()

        // Only use the included Cloudflare Workers AI provider for background title and tag
        // generation. Skip non-Cloudflare / BYOK providers so we never waste users' paid
        // API tokens just to create a snippet title and tags.
        if (!chatSettings.autoTitleAndTagging || chatSettings.provider != ChatProvider.CLOUDFLARE_DEMO) {
            return Result.success()
        }

        val snippet = snippetRepository.getSnippetSync(snippetId) ?: return Result.success()
        val language = snippet.language ?: snippet.detectedLanguage ?: "code"

        return try {
            val endpointUrl =
                chatSettings.customEndpointUrl.ifBlank {
                    ChatStreamingClient.DEFAULT_CLOUDFLARE_URL
                }
            val prompt = SnippetMetadataParser.buildPrompt(code = snippet.code, language = language)
            val responseBuilder = StringBuilder()
            chatStreamingClient
                .streamCloudflareChat(
                    request =
                        CloudflareChatRequest(
                            prompt = prompt,
                            language = language,
                        ),
                    endpointUrl = endpointUrl,
                ).collect { chunk ->
                    responseBuilder.append(chunk)
                }

            val parsed = SnippetMetadataParser.parse(responseBuilder.toString(), language)
            if (parsed.title == null && parsed.tags.isEmpty()) {
                return Result.success()
            }

            // Re-read the snippet before persisting so any user edits or deletions made while the
            // network request was in flight are respected.
            val latest = snippetRepository.getSnippetSync(snippetId) ?: return Result.success()
            val updatedTitle =
                if (initialTitle == null || latest.title == initialTitle) {
                    parsed.title ?: latest.title
                } else {
                    latest.title
                }
            val existingTagNames = latest.tags.map { it.name.lowercase() }.toSet()
            val newTags =
                parsed.tags
                    .filterNot { it in existingTagNames }
                    .map { Tag(name = it) }
            val mergedTags = (latest.tags + newTags).take(MAX_TOTAL_TAGS)

            if (updatedTitle != latest.title || mergedTags != latest.tags) {
                snippetRepository.updateSnippet(
                    latest.copy(
                        title = updatedTitle,
                        tags = mergedTags,
                    ),
                )
            }
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (_: ChatApiException) {
            if (runAttemptCount < MAX_RETRY_ATTEMPTS) Result.retry() else Result.failure()
        } catch (_: IOException) {
            if (runAttemptCount < MAX_RETRY_ATTEMPTS) Result.retry() else Result.failure()
        } catch (_: Exception) {
            // Malformed model output should not fail noisily; keep the fallback first-line title.
            Result.failure()
        }
    }

    @WorkerKey(EnrichSnippetMetadataWorker::class)
    @ContributesIntoMap(
        AppScope::class,
        binding = binding<AppWorkerFactory.WorkerInstanceFactory<*>>(),
    )
    @AssistedFactory
    abstract class Factory : AppWorkerFactory.WorkerInstanceFactory<EnrichSnippetMetadataWorker>

    companion object {
        const val KEY_SNIPPET_ID = "snippet_id"
        const val KEY_INITIAL_TITLE = "initial_title"
        private const val MAX_RETRY_ATTEMPTS = 3
        private const val MAX_TOTAL_TAGS = 6
    }
}

@Serializable
internal data class GeneratedSnippetMetadataPayload(
    @SerialName("title")
    val title: String? = null,
    @SerialName("tags")
    val tags: List<String> = emptyList(),
)

internal data class ParsedSnippetMetadata(
    val title: String?,
    val tags: List<String>,
)

internal object SnippetMetadataParser {
    private const val MAX_PROMPT_CODE_CHARS = 4_000
    private const val MAX_TITLE_CHARS = 60
    private const val MAX_GENERATED_TAGS = 3

    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    fun buildPrompt(
        code: String,
        language: String,
    ): String {
        val truncatedCode = code.take(MAX_PROMPT_CODE_CHARS)
        return """
            Generate a concise, descriptive title (3 to 7 words, max 50 characters, no quotes) and 2 to 3 short lowercase topic tags (kebab-case, excluding "$language" and "ai-chat") for the following $language code snippet.
            Respond ONLY with valid JSON in this exact format:
            {"title": "...", "tags": ["tag-one", "tag-two"]}

            ```$language
            $truncatedCode
            ```
            """.trimIndent()
    }

    fun parse(
        rawResponse: String,
        language: String,
    ): ParsedSnippetMetadata {
        val jsonText = extractJsonObject(rawResponse) ?: return ParsedSnippetMetadata(null, emptyList())
        val payload =
            runCatching {
                json.decodeFromString<GeneratedSnippetMetadataPayload>(jsonText)
            }.getOrNull() ?: return ParsedSnippetMetadata(null, emptyList())

        val sanitizedTitle = sanitizeTitle(payload.title)
        val sanitizedTags = sanitizeTags(payload.tags, language)
        return ParsedSnippetMetadata(title = sanitizedTitle, tags = sanitizedTags)
    }

    private fun extractJsonObject(rawResponse: String): String? {
        val stripped =
            rawResponse
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
        val startIndex = stripped.indexOf('{')
        val endIndex = stripped.lastIndexOf('}')
        if (startIndex == -1 || endIndex <= startIndex) return null
        return stripped.substring(startIndex, endIndex + 1)
    }

    private fun sanitizeTitle(rawTitle: String?): String? {
        val cleaned =
            rawTitle
                ?.replace('\n', ' ')
                ?.replace('\r', ' ')
                ?.trim()
                ?.trim('"', '\'', '`')
                ?.replace(Regex("\\s+"), " ")
                ?.take(MAX_TITLE_CHARS)
                ?.trim()
        return cleaned?.takeIf { it.isNotBlank() }
    }

    private fun sanitizeTags(
        rawTags: List<String>,
        language: String,
    ): List<String> {
        val excludedLanguage = language.lowercase().trim()
        return rawTags
            .asSequence()
            .map { tag ->
                tag
                    .trim()
                    .lowercase()
                    .removePrefix("#")
                    .replace(Regex("[\\s_]+"), "-")
                    .replace(Regex("[^a-z0-9-]"), "")
                    .trim('-')
            }.filter { it.isNotBlank() && it != "ai-chat" && it != excludedLanguage }
            .distinct()
            .take(MAX_GENERATED_TAGS)
            .toList()
    }
}
