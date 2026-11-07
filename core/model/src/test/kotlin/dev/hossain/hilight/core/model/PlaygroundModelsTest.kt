package dev.hossain.hilight.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PlaygroundModelsTest {
    @Test
    fun fromLanguage_resolvesSupportedLanguagesAndAliases() {
        assertThat(PlaygroundLanguage.fromLanguage("kotlin")).isEqualTo(PlaygroundLanguage.KOTLIN)
        assertThat(PlaygroundLanguage.fromLanguage("kt")).isEqualTo(PlaygroundLanguage.KOTLIN)
        assertThat(PlaygroundLanguage.fromLanguage("KOTLIN")).isEqualTo(PlaygroundLanguage.KOTLIN)

        assertThat(PlaygroundLanguage.fromLanguage("rust")).isEqualTo(PlaygroundLanguage.RUST)
        assertThat(PlaygroundLanguage.fromLanguage("rs")).isEqualTo(PlaygroundLanguage.RUST)

        assertThat(PlaygroundLanguage.fromLanguage("go")).isEqualTo(PlaygroundLanguage.GO)
        assertThat(PlaygroundLanguage.fromLanguage("golang")).isEqualTo(PlaygroundLanguage.GO)

        assertThat(PlaygroundLanguage.fromLanguage("python")).isEqualTo(PlaygroundLanguage.PYTHON)
        assertThat(PlaygroundLanguage.fromLanguage("py")).isEqualTo(PlaygroundLanguage.PYTHON)
        assertThat(PlaygroundLanguage.fromLanguage("python3")).isEqualTo(PlaygroundLanguage.PYTHON)

        assertThat(PlaygroundLanguage.fromLanguage("typescript")).isEqualTo(PlaygroundLanguage.TYPESCRIPT)
        assertThat(PlaygroundLanguage.fromLanguage("ts")).isEqualTo(PlaygroundLanguage.TYPESCRIPT)
    }

    @Test
    fun fromLanguage_returnsNullForUnsupportedLanguages() {
        assertThat(PlaygroundLanguage.fromLanguage("json")).isNull()
        assertThat(PlaygroundLanguage.fromLanguage("markdown")).isNull()
        assertThat(PlaygroundLanguage.fromLanguage("html")).isNull()
        assertThat(PlaygroundLanguage.fromLanguage("swift")).isNull()
        assertThat(PlaygroundLanguage.fromLanguage("")).isNull()
        assertThat(PlaygroundLanguage.fromLanguage(null)).isNull()
    }

    @Test
    fun isSupported_returnsTrueOnlyForSupportedLanguages() {
        assertThat(PlaygroundLanguage.isSupported("kotlin")).isTrue()
        assertThat(PlaygroundLanguage.isSupported("rs")).isTrue()
        assertThat(PlaygroundLanguage.isSupported("javascript")).isFalse()
        assertThat(PlaygroundLanguage.isSupported(null)).isFalse()
    }
}
