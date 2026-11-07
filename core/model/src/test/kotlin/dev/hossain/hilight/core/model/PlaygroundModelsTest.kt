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

        assertThat(PlaygroundLanguage.fromLanguage("java")).isEqualTo(PlaygroundLanguage.JAVA)
        assertThat(PlaygroundLanguage.fromLanguage("swift")).isEqualTo(PlaygroundLanguage.SWIFT)
    }

    @Test
    fun fromLanguage_returnsNullForUnsupportedLanguages() {
        assertThat(PlaygroundLanguage.fromLanguage("json")).isNull()
        assertThat(PlaygroundLanguage.fromLanguage("markdown")).isNull()
        assertThat(PlaygroundLanguage.fromLanguage("html")).isNull()
        assertThat(PlaygroundLanguage.fromLanguage("c")).isNull()
        assertThat(PlaygroundLanguage.fromLanguage("")).isNull()
        assertThat(PlaygroundLanguage.fromLanguage(null)).isNull()
    }

    @Test
    fun isSupported_returnsTrueOnlyForSupportedLanguages() {
        assertThat(PlaygroundLanguage.isSupported("kotlin")).isTrue()
        assertThat(PlaygroundLanguage.isSupported("rs")).isTrue()
        assertThat(PlaygroundLanguage.isSupported("java")).isTrue()
        assertThat(PlaygroundLanguage.isSupported("swift")).isTrue()
        assertThat(PlaygroundLanguage.isSupported("javascript")).isFalse()
        assertThat(PlaygroundLanguage.isSupported(null)).isFalse()
    }

    @Test
    fun playgroundSettings_defaultIsDisabled() {
        val settings = PlaygroundSettings()
        assertThat(settings.isEnabled).isFalse()
        assertThat(settings.hasAcceptedDisclaimer).isFalse()
    }

    @Test
    fun defaultAttributions_containsAllSupportedLanguages() {
        val attributions = PlaygroundAttributions.DEFAULT_ATTRIBUTIONS
        assertThat(attributions.attributions).hasSize(7)

        val kotlin = attributions.findForLanguage("kotlin")
        assertThat(kotlin).isNotNull()
        assertThat(kotlin?.upstreamService).isEqualTo("JetBrains Kotlin Playground")

        val rust = attributions.findForLanguage("rs")
        assertThat(rust).isNotNull()
        assertThat(rust?.upstreamService).isEqualTo("Rust Playground")

        val go = attributions.findForLanguage("golang")
        assertThat(go).isNotNull()
        assertThat(go?.upstreamService).isEqualTo("The Go Playground")

        val python = attributions.findForLanguage("py")
        assertThat(python).isNotNull()
        assertThat(python?.upstreamService).isEqualTo("Compiler Explorer")

        val ts = attributions.findForLanguage("ts")
        assertThat(ts).isNotNull()
        assertThat(ts?.upstreamService).isEqualTo("Codapi")

        val java = attributions.findForLanguage("java")
        assertThat(java).isNotNull()
        assertThat(java?.upstreamService).isEqualTo("Codapi")

        val swift = attributions.findForLanguage("swift")
        assertThat(swift).isNotNull()
        assertThat(swift?.upstreamService).isEqualTo("Codapi")

        assertThat(attributions.findForLanguage("ruby")).isNull()
    }
}
