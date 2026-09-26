package dev.hossain.hilight.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AppearanceSettingsTest {
    @Test
    fun defaultSettings_pinnedValues() {
        val default = AppearanceSettings.Default

        assertThat(default.themeMode).isEqualTo(ThemeMode.SYSTEM)
        assertThat(default.lightThemeId).isEqualTo("tomorrow")
        assertThat(default.darkThemeId).isEqualTo("tomorrow-night")
        assertThat(default.fontSize).isEqualTo(14)
        assertThat(default.monospaceFamily).isEqualTo("default")
        assertThat(default.showLineNumbers).isTrue()
        assertThat(default.softWrap).isTrue()
        assertThat(default.snippetListViewMode).isEqualTo(SnippetListViewMode.CARDS)
    }
}
