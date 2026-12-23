package dev.hossain.hilight.feature.snippetdetail

import com.google.common.truth.Truth.assertThat
import dev.hossain.highlight.ui.LineConfig
import dev.hossain.highlight.ui.LineDecoration
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import org.junit.Test

class ErrorLineConfigTest {
    @Test
    fun `maps compilation error lines to error decorations`() {
        val result =
            PlaygroundExecutionResult.CompilationError(
                diagnostic = "File.kt:3:5: error: unresolved reference 'foo'",
            )

        val config = resolveErrorLineConfig(executionResult = result, lineCount = 10)

        assertThat(config.decorations).containsEntry(3, LineDecoration.Error)
        assertThat(config.decorations).hasSize(1)
    }

    @Test
    fun `falls back to default config when error line exceeds snippet length`() {
        val result =
            PlaygroundExecutionResult.CompilationError(
                diagnostic = "File.kt:25:5: error: unexpected token",
            )

        val config = resolveErrorLineConfig(executionResult = result, lineCount = 5)

        assertThat(config).isEqualTo(LineConfig.Default)
    }

    @Test
    fun `returns default config for non-error execution results`() {
        assertThat(resolveErrorLineConfig(executionResult = null, lineCount = 10)).isEqualTo(LineConfig.Default)
        assertThat(
            resolveErrorLineConfig(
                executionResult = PlaygroundExecutionResult.Success(output = "ok"),
                lineCount = 10,
            ),
        ).isEqualTo(LineConfig.Default)
    }
}
