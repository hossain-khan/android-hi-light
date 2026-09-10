package dev.hossain.hilight.core.highlight

import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.highlight.detection.LanguageDetector
import org.junit.Test

class LanguageDetectorTest {
    @Test
    fun `computeConfidence returns zero for empty or blank language`() {
        assertThat(LanguageDetector.computeConfidence("", spanCount = 5, codeLength = 20)).isEqualTo(0.0f)
        assertThat(LanguageDetector.computeConfidence("   ", spanCount = 5, codeLength = 20)).isEqualTo(0.0f)
    }

    @Test
    fun `computeConfidence returns zero for zero span count or code length`() {
        assertThat(LanguageDetector.computeConfidence("kotlin", spanCount = 0, codeLength = 20)).isEqualTo(0.0f)
        assertThat(LanguageDetector.computeConfidence("kotlin", spanCount = 5, codeLength = 0)).isEqualTo(0.0f)
    }

    @Test
    fun `high span count yields confidence above threshold`() {
        val confidence = LanguageDetector.computeConfidence("kotlin", spanCount = 5, codeLength = 100)
        assertThat(confidence).isAtLeast(LanguageDetector.CONFIDENCE_THRESHOLD)
    }

    @Test
    fun `low span count yields confidence below threshold`() {
        val confidence = LanguageDetector.computeConfidence("kotlin", spanCount = 1, codeLength = 100)
        assertThat(confidence).isLessThan(LanguageDetector.CONFIDENCE_THRESHOLD)
    }

    @Test
    fun `CONFIDENCE_THRESHOLD is set to 0_50f`() {
        assertThat(LanguageDetector.CONFIDENCE_THRESHOLD).isEqualTo(0.50f)
    }
}
