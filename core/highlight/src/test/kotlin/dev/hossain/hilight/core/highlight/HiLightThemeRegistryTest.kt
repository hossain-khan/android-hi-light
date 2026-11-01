package dev.hossain.hilight.core.highlight

import com.google.common.truth.Truth.assertThat
import dev.hossain.highlight.engine.HighlightTheme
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
    fun `legacy theme id aliases resolve to canonical themes`() {
        // Legacy IDs stored in user preferences
        assertThat(HiLightThemeRegistry.resolve("github-light")?.name).isEqualTo("github")
        assertThat(HiLightThemeRegistry.resolve("dracula-dark")?.name).isEqualTo("dracula")
        assertThat(HiLightThemeRegistry.resolve("alucard-light")?.name).isEqualTo("alucard")

        assertThat(HiLightThemeRegistry.findDescriptor("github-light")?.id).isEqualTo("github")
        assertThat(HiLightThemeRegistry.findDescriptor("dracula-dark")?.id).isEqualTo("dracula")
        assertThat(HiLightThemeRegistry.findDescriptor("alucard-light")?.id).isEqualTo("alucard")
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

    @Test
    fun `delegates directly to HighlightTheme bundled collections`() {
        assertThat(HiLightThemeRegistry.themes).isEqualTo(HighlightTheme.bundled)
        assertThat(HiLightThemeRegistry.lightThemes).isEqualTo(HighlightTheme.bundledLight)
        assertThat(HiLightThemeRegistry.darkThemes).isEqualTo(HighlightTheme.bundledDark)
    }

    @Test
    fun `themeSets define valid light and dark theme ids that resolve in registry`() {
        assertThat(HiLightThemeRegistry.themeSets).isNotEmpty()
        HiLightThemeRegistry.themeSets.forEach { set ->
            assertThat(HiLightThemeRegistry.resolve(set.lightThemeId)).isNotNull()
            assertThat(HiLightThemeRegistry.resolve(set.darkThemeId)).isNotNull()
            assertThat(HiLightThemeRegistry.findDescriptor(set.lightThemeId)?.isDark).isFalse()
            assertThat(HiLightThemeRegistry.findDescriptor(set.darkThemeId)?.isDark).isTrue()
            assertThat(set.description).isNotEmpty()
        }
    }

    @Test
    fun `findThemeSetFor resolves exact match, legacy aliases, and fallbacks`() {
        // Exact match
        val tomorrow = HiLightThemeRegistry.findThemeSetFor("tomorrow", "tomorrow-night")
        assertThat(tomorrow?.id).isEqualTo("tomorrow")

        // Legacy aliases
        val github = HiLightThemeRegistry.findThemeSetFor("github-light", "github-dark")
        assertThat(github?.id).isEqualTo("github")

        val dracula = HiLightThemeRegistry.findThemeSetFor("alucard-light", "dracula-dark")
        assertThat(dracula?.id).isEqualTo("dracula")

        // Partial match
        val partial = HiLightThemeRegistry.findThemeSetFor("atom-one-light", "unknown-dark")
        assertThat(partial?.id).isEqualTo("atom-one")
    }
}
