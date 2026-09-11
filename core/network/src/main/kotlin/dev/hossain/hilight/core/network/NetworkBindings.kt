package dev.hossain.hilight.core.network

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

/**
 * Metro bindings for the networking layer contributed to [AppScope].
 *
 * Provides the shared [OkHttpClient] and [Json] instances as singletons
 * using [ContributesTo] so they are automatically aggregated into the app's
 * dependency graph without requiring manual wiring.
 */
@ContributesTo(AppScope::class)
@BindingContainer
object NetworkBindings {
    /**
     * Provides a configured [OkHttpClient] with:
     * - HTTP request/response logging (body level)
     * - 30-second connect and read timeouts
     */
    @Provides
    @SingleIn(AppScope::class)
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient
            .Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                },
            ).connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

    /**
     * Provides a [Json] instance configured to be lenient with unknown keys,
     * ensuring forward-compatibility as the API evolves.
     */
    @Provides
    @SingleIn(AppScope::class)
    fun provideJson(): Json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            encodeDefaults = true
        }
}
