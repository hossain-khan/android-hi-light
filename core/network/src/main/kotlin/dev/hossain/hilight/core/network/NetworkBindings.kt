package dev.hossain.hilight.core.network

import android.app.Application
import android.content.pm.ApplicationInfo
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/**
 * Metro bindings for the networking layer contributed to [AppScope].
 *
 * Provides the shared [OkHttpClient], [Json], and [GitHubGistApi] instances as singletons
 * using [ContributesTo] so they are automatically aggregated into the app's
 * dependency graph without requiring manual wiring.
 */
@ContributesTo(AppScope::class)
@BindingContainer
object NetworkBindings {
    val SENSITIVE_HEADERS_TO_REDACT =
        setOf(
            "Authorization",
            "X-Api-Key",
            "api-key",
            "Cookie",
            "Set-Cookie",
        )

    /**
     * Creates a configured [HttpLoggingInterceptor] with sensitive authorization and cookie
     * headers strictly redacted.
     */
    fun createLoggingInterceptor(
        level: HttpLoggingInterceptor.Level = HttpLoggingInterceptor.Level.BASIC,
        logger: HttpLoggingInterceptor.Logger = HttpLoggingInterceptor.Logger.DEFAULT,
    ): HttpLoggingInterceptor =
        HttpLoggingInterceptor(logger).apply {
            this.level = level
            SENSITIVE_HEADERS_TO_REDACT.forEach { redactHeader(it) }
        }

    /**
     * Creates an [OkHttpClient] instance.
     *
     * In release builds ([isDebuggable] is `false`), no HTTP logging interceptor is attached
     * to prevent sensitive authorization tokens, source code, and prompts from leaking into logs.
     *
     * In debug builds ([isDebuggable] is `true`), an [HttpLoggingInterceptor] is attached with
     * [loggingLevel] (defaults to [HttpLoggingInterceptor.Level.BASIC]) and sensitive authentication
     * headers are strictly redacted.
     */
    fun createOkHttpClient(
        isDebuggable: Boolean = false,
        loggingLevel: HttpLoggingInterceptor.Level = HttpLoggingInterceptor.Level.BASIC,
        logger: HttpLoggingInterceptor.Logger = HttpLoggingInterceptor.Logger.DEFAULT,
    ): OkHttpClient {
        val builder =
            OkHttpClient
                .Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)

        if (isDebuggable) {
            builder.addInterceptor(createLoggingInterceptor(loggingLevel, logger))
        }

        return builder.build()
    }

    /**
     * Provides a configured [OkHttpClient] singleton for the application.
     * Detects debuggability from [application] to determine whether logging should be attached.
     */
    @Provides
    @SingleIn(AppScope::class)
    fun provideOkHttpClient(application: Application): OkHttpClient {
        val isDebuggable = (application.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        return createOkHttpClient(isDebuggable = isDebuggable)
    }

    /**
     * Provides a [Json] instance configured to be lenient with unknown keys,
     * ensuring forward-compatibility as the API evolves.
     */
    @OptIn(ExperimentalSerializationApi::class)
    @Provides
    @SingleIn(AppScope::class)
    fun provideJson(): Json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            encodeDefaults = true
            explicitNulls = false
        }

    /**
     * Provides configured [GitHubGistApi] Retrofit service for GitHub Gists.
     */
    @Provides
    @SingleIn(AppScope::class)
    fun provideGitHubGistApi(
        okHttpClient: OkHttpClient,
        json: Json,
    ): GitHubGistApi {
        val githubClient =
            okHttpClient
                .newBuilder()
                .addInterceptor { chain ->
                    val original = chain.request()
                    val requestBuilder =
                        original
                            .newBuilder()
                            .header("Accept", "application/vnd.github+json")
                            .header("X-GitHub-Api-Version", "2022-11-28")
                            .header("User-Agent", "Snippet-Android")
                    chain.proceed(requestBuilder.build())
                }.build()

        val contentType = "application/json".toMediaType()
        return Retrofit
            .Builder()
            .baseUrl("https://api.github.com/")
            .client(githubClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(GitHubGistApi::class.java)
    }

    /**
     * Provides configured [PlaygroundApi] Retrofit service for Edge Code Playground.
     */
    @Provides
    @SingleIn(AppScope::class)
    fun providePlaygroundApi(
        okHttpClient: OkHttpClient,
        json: Json,
    ): PlaygroundApi {
        val playgroundClient =
            okHttpClient
                .newBuilder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val original = chain.request()
                    val requestBuilder =
                        original
                            .newBuilder()
                            .header("X-Client-Id", "Snippet-Android")
                    chain.proceed(requestBuilder.build())
                }.build()

        val contentType = "application/json".toMediaType()
        return Retrofit
            .Builder()
            .baseUrl(PlaygroundApi.DEFAULT_BASE_URL)
            .client(playgroundClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(PlaygroundApi::class.java)
    }
}
