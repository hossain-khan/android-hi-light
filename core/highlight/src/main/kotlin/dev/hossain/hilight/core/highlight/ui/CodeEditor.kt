package dev.hossain.hilight.core.highlight.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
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
import dev.hossain.hilight.core.designsystem.theme.resolveMonospaceFontFamily
import dev.hossain.hilight.core.highlight.provider.LocalAppearanceSettings
import dev.hossain.hilight.core.model.AppearanceSettings

/**
 * Wraps [SyntaxHighlightedTextEditor] for code editing in HiLight.
 *
 * Configures typography and styling according to [AppearanceSettings].
 * Wraps lines when `appearanceSettings.softWrap` is enabled, or enables horizontal scrolling when disabled.
 */
@OptIn(ExperimentalHighlightApi::class)
@Composable
fun CodeEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    language: String,
    modifier: Modifier = Modifier,
    appearanceSettings: AppearanceSettings = LocalAppearanceSettings.current,
    horizontalScrollState: ScrollState? = if (appearanceSettings.softWrap) null else rememberScrollState(),
) {
    val fontSize = appearanceSettings.fontSize.sp
    val lineHeight = (appearanceSettings.fontSize * 1.45f).sp
    val fontFamily =
        remember(appearanceSettings.monospaceFamily) {
            resolveMonospaceFontFamily(appearanceSettings.monospaceFamily)
        }

    val effectiveTextStyle =
        remember(fontSize, lineHeight, fontFamily) {
            MonospaceCodeStyle.copy(
                fontSize = fontSize,
                lineHeight = lineHeight,
                fontFamily = fontFamily,
            )
        }

    SyntaxHighlightedTextEditor(
        value = value,
        onValueChange = onValueChange,
        language = language,
        modifier = modifier.fillMaxWidth(),
        textStyle = effectiveTextStyle,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(16.dp),
        horizontalScrollState = horizontalScrollState,
    )
}
