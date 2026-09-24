package dev.hossain.hilight.core.highlight

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ComposeHighlightInfoTest {
    @Test
    fun `version is non-empty and matches semantic version pattern`() {
        assertThat(ComposeHighlightInfo.VERSION).isNotEmpty()
        // Semantic version: MAJOR.MINOR.PATCH with optional pre-release suffix
        assertThat(ComposeHighlightInfo.VERSION).matches("""^\d+\.\d+\.\d+.*$""")
    }

    @Test
    fun `gradle coordinate matches convention and includes version`() {
        assertThat(ComposeHighlightInfo.GRADLE_COORDINATE)
            .isEqualTo("dev.hossain:compose-highlight:${ComposeHighlightInfo.VERSION}")
    }
}
