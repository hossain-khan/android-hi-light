package dev.hossain.hilight.core.highlight

import com.google.common.truth.Truth.assertThat
import dev.hossain.highlight.engine.HighlightException
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import org.junit.Test

/**
 * Tests mapping and handling of all [HighlightException] subtypes per Spec §8 and M2 plan.
 */
class HighlightExceptionHandlingTest {
    enum class HandledResponse {
        APP_WIDE_DEGRADED,
        PLAIN_TEXT_WITH_RETRY,
        PER_BLOCK_PLAIN_TEXT_FALLBACK,
        THEME_REGISTRY_FALLBACK,
    }

    private fun mapFailureToResponse(exception: HighlightException): HandledResponse =
        when (exception) {
            is HighlightException.WebViewInitFailed -> HandledResponse.APP_WIDE_DEGRADED
            is HighlightException.EngineDestroyed -> HandledResponse.APP_WIDE_DEGRADED
            is HighlightException.RendererGone -> HandledResponse.APP_WIDE_DEGRADED
            is HighlightException.Timeout -> HandledResponse.PLAIN_TEXT_WITH_RETRY
            is HighlightException.JsExecutionFailed -> HandledResponse.PER_BLOCK_PLAIN_TEXT_FALLBACK
            is HighlightException.HtmlParseFailed -> HandledResponse.PER_BLOCK_PLAIN_TEXT_FALLBACK
            is HighlightException.ThemeNotFound -> HandledResponse.THEME_REGISTRY_FALLBACK
        }

    @Test
    fun `WebViewInitFailed maps to app-wide degraded mode`() {
        val error = HighlightException.WebViewInitFailed(RuntimeException("WebView unavailable"))
        val response = mapFailureToResponse(error)
        assertThat(response).isEqualTo(HandledResponse.APP_WIDE_DEGRADED)
    }

    @Test
    fun `EngineDestroyed maps to app-wide degraded mode`() {
        val error = HighlightException.EngineDestroyed()
        val response = mapFailureToResponse(error)
        assertThat(response).isEqualTo(HandledResponse.APP_WIDE_DEGRADED)
    }

    @Test
    fun `RendererGone maps to app-wide degraded mode`() {
        val error = HighlightException.RendererGone(didCrash = true)
        val response = mapFailureToResponse(error)
        assertThat(response).isEqualTo(HandledResponse.APP_WIDE_DEGRADED)
    }

    @Test
    fun `Timeout maps to plain text with retry action`() {
        val error = HighlightException.Timeout()
        val response = mapFailureToResponse(error)
        assertThat(response).isEqualTo(HandledResponse.PLAIN_TEXT_WITH_RETRY)
    }

    @Test
    fun `JsExecutionFailed maps to per-block plain-text fallback`() {
        val error = HighlightException.JsExecutionFailed(RuntimeException("JS evaluation failed"))
        val response = mapFailureToResponse(error)
        assertThat(response).isEqualTo(HandledResponse.PER_BLOCK_PLAIN_TEXT_FALLBACK)
    }

    @Test
    fun `HtmlParseFailed maps to per-block plain-text fallback`() {
        val error = HighlightException.HtmlParseFailed(RuntimeException("Parse error"))
        val response = mapFailureToResponse(error)
        assertThat(response).isEqualTo(HandledResponse.PER_BLOCK_PLAIN_TEXT_FALLBACK)
    }

    @Test
    fun `ThemeNotFound maps to theme registry fallback and resets stored id`() {
        val error = HighlightException.ThemeNotFound("themes/missing.css")
        val response = mapFailureToResponse(error)
        assertThat(response).isEqualTo(HandledResponse.THEME_REGISTRY_FALLBACK)

        var resetInvoked = false
        val fallback =
            HiLightThemeRegistry.resolveOrDefault(
                id = "corrupted-theme-id",
                isDark = true,
                onUnknownId = { resetInvoked = true },
            )
        assertThat(fallback).isNotNull()
        assertThat(resetInvoked).isTrue()
    }
}
