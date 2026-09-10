package dev.hossain.hilight.core.highlight.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hossain.highlight.ui.ExperimentalHighlightApi
import dev.hossain.highlight.ui.SyntaxHighlightedTextEditor
import dev.hossain.hilight.core.designsystem.theme.MonospaceCodeStyle
import dev.hossain.hilight.core.model.AppearanceSettings

/**
 * Wraps [SyntaxHighlightedTextEditor] for code editing in HiLight.
 *
 * Configures typography and styling according to [AppearanceSettings].
 */
@OptIn(ExperimentalHighlightApi::class)
@Composable
fun CodeEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    language: String,
    modifier: Modifier = Modifier,
    appearanceSettings: AppearanceSettings = AppearanceSettings.Default,
) {
    val fontSize = appearanceSettings.fontSize.sp
    val lineHeight = (appearanceSettings.fontSize * 1.45f).sp

    val effectiveTextStyle =
        remember(fontSize, lineHeight) {
            MonospaceCodeStyle.copy(
                fontSize = fontSize,
                lineHeight = lineHeight,
            )
        }

    SyntaxHighlightedTextEditor(
        value = value,
        onValueChange = onValueChange,
        language = language,
        modifier = modifier.fillMaxWidth(),
        textStyle = effectiveTextStyle,
        shape = MaterialTheme.shapes.medium,
        contentPadding =
            androidx.compose.foundation.layout
                .PaddingValues(16.dp),
    )
}
