package dev.hossain.hilight.feature.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.hossain.hilight.core.highlight.ui.StreamingMarkdown
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatSegment

@Composable
internal fun UserMessageBubble(
    text: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AssistantThinkingRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CircularWavyProgressIndicator(
            modifier = Modifier.size(16.dp),
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "Thinking...",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Renders a single assistant [ChatSegment]. Prose is rendered as Markdown text; a code segment
 * reuses [StreamingMarkdown] (via a fenced block) so it keeps the existing syntax-highlighted
 * code block plus its Save/Export action row - now confined to a small, tappable item.
 */
@Composable
internal fun AssistantSegment(
    segment: ChatSegment,
    isSnippetSaved: (String) -> Boolean,
    onSaveToNotebook: (String, String?) -> Unit,
    onExportImage: (String, String?) -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier,
    appearanceSettings: AppearanceSettings = AppearanceSettings.Default,
    isStreaming: Boolean = false,
    onOpenInEditor: ((String, String?) -> Unit)? = null,
    canRunLanguage: ((String) -> Boolean)? = null,
    onRunCode: ((String, String) -> Unit)? = null,
) {
    val activeRunCode = if (isStreaming) null else onRunCode
    when (segment) {
        is ChatSegment.Prose -> {
            if (segment.text.isNotBlank()) {
                StreamingMarkdown(
                    content = segment.text,
                    modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    appearanceSettings = appearanceSettings,
                    isSnippetSaved = isSnippetSaved,
                    onSaveToNotebook = onSaveToNotebook,
                    onOpenInEditor = onOpenInEditor,
                    canRunLanguage = canRunLanguage,
                    onRunCode = activeRunCode,
                    onExportImage = onExportImage,
                    onShowSnackbar = onShowSnackbar,
                )
            }
        }

        is ChatSegment.Code -> {
            // Re-wrap code in fenced backticks so StreamingMarkdown's AST parses it into StreamingCodeBlock,
            // automatically wiring language badge chips, syntax theme selection, and the full action row
            // (Run, Save to Notebook, Open in Editor, Export Image, Copy) without duplicating code block UI chrome.
            val fence = "```${segment.language.orEmpty()}\n${segment.code}\n```"
            StreamingMarkdown(
                content = fence,
                modifier = modifier.fillMaxWidth(),
                appearanceSettings = appearanceSettings,
                fallbackLanguage = segment.language,
                isSnippetSaved = isSnippetSaved,
                onSaveToNotebook = onSaveToNotebook,
                onOpenInEditor = onOpenInEditor,
                canRunLanguage = canRunLanguage,
                onRunCode = activeRunCode,
                onExportImage = onExportImage,
                onShowSnackbar = onShowSnackbar,
            )
        }
    }
}
