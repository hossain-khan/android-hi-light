package dev.hossain.hilight.core.highlight

import androidx.compose.ui.graphics.Color
import com.google.common.truth.Truth.assertThat
import dev.hossain.highlight.engine.HighlightTheme
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.highlight.theme.isDarkTheme
import org.junit.Test

class HighlightThemeExtTest {
    @Test
    fun `bundled light themes return false for isDarkTheme`() {
        HiLightThemeRegistry.lightThemes.forEach { descriptor ->
            val theme = HiLightThemeRegistry.resolve(descriptor.id)
            assertThat(theme).isNotNull()
            assertThat(theme!!.isDarkTheme()).isFalse()
        }
    }

    @Test
    fun `bundled dark themes return true for isDarkTheme`() {
        HiLightThemeRegistry.darkThemes.forEach { descriptor ->
            val theme = HiLightThemeRegistry.resolve(descriptor.id)
            assertThat(theme).isNotNull()
            assertThat(theme!!.isDarkTheme()).isTrue()
        }
    }

    @Test
    fun `custom theme with white background returns false for isDarkTheme`() {
        val lightTheme =
            HighlightTheme.fromColorMap(
                name = "custom-light",
                colorMap = emptyMap(),
                backgroundColor = Color.White,
                defaultTextColor = Color.Black,
            )
        assertThat(lightTheme.isDarkTheme()).isFalse()
    }

    @Test
    fun `custom theme with dark background returns true for isDarkTheme`() {
        val darkTheme =
            HighlightTheme.fromColorMap(
                name = "custom-dark",
                colorMap = emptyMap(),
                backgroundColor = Color(0xFF1E1E1E),
                defaultTextColor = Color.White,
            )
        assertThat(darkTheme.isDarkTheme()).isTrue()
    }
}
