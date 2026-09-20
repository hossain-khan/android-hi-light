package dev.hossain.hilight.core.highlight.detection

import dev.hossain.highlight.engine.AutoHighlightResult
import dev.hossain.highlight.engine.HighlightEngine
import dev.hossain.highlight.engine.HighlightTheme
import kotlin.math.min

/**
 * Result of automatic language detection.
 *
 * @property language Detected language identifier, or null if confidence was below threshold.
 * @property confidence Confidence score between 0.0f and 1.0f.
 * @property rawResult The underlying result from Highlight.js, if detection succeeded.
 */
data class DetectionResult(
    val language: String?,
    val confidence: Float,
    val rawResult: AutoHighlightResult? = null,
)

/**
 * Evaluates automatic language detection results from Highlight.js.
 */
object LanguageDetector {
    /**
     * Minimum confidence score (0.0 to 1.0) required to accept Highlight.js auto-detection.
     * Below 0.50, callers should fall back to plain text and surface the language picker sheet.
     * This prevents false positives on ambiguous single-line snippets (e.g., "x = 1").
     */
    const val CONFIDENCE_THRESHOLD: Float = 0.50f

    /**
     * Computes a normalized confidence score based on detected language, token span count,
     * and code line density.
     */
    fun computeConfidence(
        detectedLanguage: String,
        spanCount: Int,
        codeLength: Int,
    ): Float {
        if (detectedLanguage.isBlank() || spanCount <= 0 || codeLength <= 0) {
            return 0.0f
        }

        // Higher token count relative to snippet size yields higher confidence
        // A minimum of 3 syntax spans is required to cross the 0.50 threshold reliably
        val tokenScore = min(1.0f, spanCount / 5.0f)
        return tokenScore
    }

    /**
     * Runs auto-detection on the given code snippet and evaluates confidence against [CONFIDENCE_THRESHOLD].
     * Returns the detected language if confidence meets or exceeds [CONFIDENCE_THRESHOLD], or null otherwise.
     */
    suspend fun detectLanguage(
        engine: HighlightEngine,
        code: String,
        theme: HighlightTheme,
    ): DetectionResult {
        if (code.isBlank()) {
            return DetectionResult(language = null, confidence = 0.0f)
        }

        val result =
            engine.highlightAuto(code, theme).fold(
                onSuccess = { it },
                onFailure = { return DetectionResult(language = null, confidence = 0.0f) },
            )

        val confidence =
            computeConfidence(
                detectedLanguage = result.detectedLanguage,
                spanCount = result.spanCount,
                codeLength = code.length,
            )

        val resolvedLanguage =
            if (confidence >= CONFIDENCE_THRESHOLD) {
                result.detectedLanguage
            } else {
                null
            }

        return DetectionResult(
            language = resolvedLanguage,
            confidence = confidence,
            rawResult = result,
        )
    }
}
