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
}
