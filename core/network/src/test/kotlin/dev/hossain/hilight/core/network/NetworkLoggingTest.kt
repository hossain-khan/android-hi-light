package dev.hossain.hilight.core.network

import com.google.common.truth.Truth.assertThat
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import org.junit.Test

class NetworkLoggingTest {
    @Test
    fun releaseClient_hasNoLoggingInterceptor() {
        val client = NetworkBindings.createOkHttpClient(isDebuggable = false)
        val hasLoggingInterceptor = client.interceptors.any { it is HttpLoggingInterceptor }
        assertThat(hasLoggingInterceptor).isFalse()
    }

    @Test
    fun debugClient_hasLoggingInterceptorWithBasicLevel() {
        val client = NetworkBindings.createOkHttpClient(isDebuggable = true)
        val loggingInterceptors = client.interceptors.filterIsInstance<HttpLoggingInterceptor>()

        assertThat(loggingInterceptors).hasSize(1)
        assertThat(loggingInterceptors.first().level).isEqualTo(HttpLoggingInterceptor.Level.BASIC)
    }

    @Test
    fun debugClient_doesNotLogBodiesByDefault() {
        val client = NetworkBindings.createOkHttpClient(isDebuggable = true)
        val interceptor = client.interceptors.filterIsInstance<HttpLoggingInterceptor>().first()

        assertThat(interceptor.level).isNotEqualTo(HttpLoggingInterceptor.Level.BODY)
    }

    @Test
    fun loggingInterceptor_redactsAuthorizationAndApiKeyHeaders() {
        val loggedMessages = mutableListOf<String>()
        val testLogger =
            HttpLoggingInterceptor.Logger { message ->
                loggedMessages.add(message)
            }

        val interceptor =
            NetworkBindings.createLoggingInterceptor(
                level = HttpLoggingInterceptor.Level.HEADERS,
                logger = testLogger,
            )

        val secretPat = "ghp_super_secret_github_pat_12345"
        val secretApiKey = "sk-live-super-secret-ai-key-67890"
        val sensitiveCookie = "session=top_secret_cookie_token"

        val request =
            Request
                .Builder()
                .url("https://api.github.com/gists")
                .header("Authorization", "Bearer $secretPat")
                .header("X-Api-Key", secretApiKey)
                .header("Cookie", sensitiveCookie)
                .build()

        val testClient =
            OkHttpClient
                .Builder()
                .addInterceptor(interceptor)
                .addInterceptor { chain ->
                    Response
                        .Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("{}".toResponseBody("application/json".toMediaType()))
                        .build()
                }.build()

        testClient.newCall(request).execute().close()

        val combinedLogs = loggedMessages.joinToString("\n")

        // Secrets must NOT appear in the logged messages
        assertThat(combinedLogs).doesNotContain(secretPat)
        assertThat(combinedLogs).doesNotContain(secretApiKey)
        assertThat(combinedLogs).doesNotContain(sensitiveCookie)

        // Headers should be redacted (OkHttp logs "██" for redacted headers)
        assertThat(combinedLogs).contains("Authorization: ██")
        assertThat(combinedLogs).contains("X-Api-Key: ██")
        assertThat(combinedLogs).contains("Cookie: ██")
    }

    @Test
    fun basicLevelLogging_doesNotLogPromptsOrCodeBodies() {
        val loggedMessages = mutableListOf<String>()
        val testLogger =
            HttpLoggingInterceptor.Logger { message ->
                loggedMessages.add(message)
            }

        val interceptor =
            NetworkBindings.createLoggingInterceptor(
                level = HttpLoggingInterceptor.Level.BASIC,
                logger = testLogger,
            )

        val secretPrompt = "Generate secret proprietary algorithm in Kotlin"
        val responseBodyContent = "fun proprietarySecret() = 42"

        val request =
            Request
                .Builder()
                .url("https://api.openai.com/v1/chat/completions")
                .post(secretPrompt.toRequestBody("text/plain".toMediaType()))
                .build()

        val testClient =
            OkHttpClient
                .Builder()
                .addInterceptor(interceptor)
                .addInterceptor { chain ->
                    Response
                        .Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(responseBodyContent.toResponseBody("text/plain".toMediaType()))
                        .build()
                }.build()

        testClient.newCall(request).execute().close()

        val combinedLogs = loggedMessages.joinToString("\n")

        // In BASIC mode, bodies are never logged
        assertThat(combinedLogs).doesNotContain(secretPrompt)
        assertThat(combinedLogs).doesNotContain(responseBodyContent)
    }
}
