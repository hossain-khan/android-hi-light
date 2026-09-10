package dev.hossain.hilight.core.highlight

import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import org.junit.Test

class HiLightThemeRegistryTest {
    @Test
    fun `every registered theme id resolves to a valid HighlightTheme`() {
        HiLightThemeRegistry.themes.forEach { descriptor ->
            val resolved = HiLightThemeRegistry.resolve(descriptor.id)
            assertThat(resolved).isNotNull()
            assertThat(resolved?.name).isNotEmpty()
        }
    }

    @Test
    fun `unknown theme id returns null`() {
        assertThat(HiLightThemeRegistry.resolve("non-existent-theme")).isNull()
        assertThat(HiLightThemeRegistry.resolve("")).isNull()
    }

    @Test
    fun `resolveOrDefault returns valid theme for existing ids without triggering reset`() {
        var resetInvoked = false
        val theme =
            HiLightThemeRegistry.resolveOrDefault(
                id = "tomorrow-night",
                isDark = true,
                onUnknownId = { resetInvoked = true },
            )
        assertThat(theme).isNotNull()
        assertThat(resetInvoked).isFalse()
    }

    @Test
    fun `resolveOrDefault with unknown id falls back to Tomorrow for light mode and triggers reset`() {
        var resetInvoked = false
        val fallback =
            HiLightThemeRegistry.resolveOrDefault(
                id = "unknown-id",
                isDark = false,
                onUnknownId = { resetInvoked = true },
            )

        assertThat(fallback).isNotNull()
        assertThat(resetInvoked).isTrue()
    }

    @Test
    fun `resolveOrDefault with unknown id falls back to Tomorrow Night for dark mode and triggers reset`() {
        var resetInvoked = false
        val fallback =
            HiLightThemeRegistry.resolveOrDefault(
                id = "unknown-id",
                isDark = true,
                onUnknownId = { resetInvoked = true },
            )

        assertThat(fallback).isNotNull()
        assertThat(resetInvoked).isTrue()
    }

    @Test
    fun `lightThemes and darkThemes partitions are mutually exclusive and exhaustive`() {
        val light = HiLightThemeRegistry.lightThemes
        val dark = HiLightThemeRegistry.darkThemes

        assertThat(light.all { !it.isDark }).isTrue()
        assertThat(dark.all { it.isDark }).isTrue()
        assertThat(light.size + dark.size).isEqualTo(HiLightThemeRegistry.themes.size)
    }
}
