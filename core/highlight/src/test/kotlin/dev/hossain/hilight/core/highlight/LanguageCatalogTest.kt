package dev.hossain.hilight.core.highlight

import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.highlight.catalog.LanguageCatalog
import org.junit.Test

class LanguageCatalogTest {
    @Test
    fun `all primary languages are recognized in allLanguages`() {
        LanguageCatalog.primaryLanguages.forEach { primary ->
            assertThat(LanguageCatalog.isSupported(primary)).isTrue()
        }
    }

    @Test
    fun `common file extensions map to appropriate language identifiers`() {
        assertThat(LanguageCatalog.fromExtension("kt")).isEqualTo("kotlin")
        assertThat(LanguageCatalog.fromExtension("kts")).isEqualTo("kotlin")
        assertThat(LanguageCatalog.fromExtension("java")).isEqualTo("java")
        assertThat(LanguageCatalog.fromExtension("py")).isEqualTo("python")
        assertThat(LanguageCatalog.fromExtension("ts")).isEqualTo("typescript")
        assertThat(LanguageCatalog.fromExtension("rs")).isEqualTo("rust")
        assertThat(LanguageCatalog.fromExtension("go")).isEqualTo("go")
        assertThat(LanguageCatalog.fromExtension("swift")).isEqualTo("swift")
        assertThat(LanguageCatalog.fromExtension("sql")).isEqualTo("sql")
        assertThat(LanguageCatalog.fromExtension("json")).isEqualTo("json")
    }

    @Test
    fun `unknown extension returns null`() {
        assertThat(LanguageCatalog.fromExtension("unknownext")).isNull()
    }

    @Test
    fun `allLanguages contains 190 or more languages`() {
        assertThat(LanguageCatalog.allLanguages.size).isAtLeast(190)
    }

    @Test
    fun `allLanguages is sorted alphabetically`() {
        val sorted = LanguageCatalog.allLanguages.sorted()
        assertThat(LanguageCatalog.allLanguages).isEqualTo(sorted)
    }

    @Test
    fun `isSupported recognizes canonical languages and aliases case-insensitively`() {
        assertThat(LanguageCatalog.isSupported("kotlin")).isTrue()
        assertThat(LanguageCatalog.isSupported("Kotlin")).isTrue()
        assertThat(LanguageCatalog.isSupported("KOTLIN")).isTrue()
        assertThat(LanguageCatalog.isSupported("html")).isTrue()
        assertThat(LanguageCatalog.isSupported("HTML")).isTrue()
        assertThat(LanguageCatalog.isSupported("fortran")).isTrue()
        assertThat(LanguageCatalog.isSupported("wasm")).isTrue()
        assertThat(LanguageCatalog.isSupported("brainfuck")).isTrue()
        assertThat(LanguageCatalog.isSupported("nonexistent_lang")).isFalse()
    }

    @Test
    fun `canonicalName maps aliases to canonical grammar names`() {
        assertThat(LanguageCatalog.canonicalName("kt")).isEqualTo("kotlin")
        assertThat(LanguageCatalog.canonicalName("js")).isEqualTo("javascript")
        assertThat(LanguageCatalog.canonicalName("ts")).isEqualTo("typescript")
        assertThat(LanguageCatalog.canonicalName("py")).isEqualTo("python")
        assertThat(LanguageCatalog.canonicalName("sh")).isEqualTo("bash")
        assertThat(LanguageCatalog.canonicalName("html")).isEqualTo("html")
        assertThat(LanguageCatalog.canonicalName("unknown")).isNull()
    }
}
