package dev.hossain.hilight.core.highlight.ui

import android.content.ClipData
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mikepenz.markdown.compose.Markdown
import com.mikepenz.markdown.compose.components.markdownComponents
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.rememberMarkdownState
import dev.hossain.hilight.core.highlight.provider.LocalAppearanceSettings
import dev.hossain.hilight.core.model.AppearanceSettings
import kotlinx.coroutines.launch
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import dev.hossain.hilight.core.designsystem.R as DesignR

/**
 * High-performance streaming Markdown renderer for LLM responses.
 *
 * Combines [multiplatform-markdown-renderer] with [StreamingCodeBlock] from `compose-highlight`:
 * 1. Hoists state with `rememberMarkdownState(content, retainState = true)` to completely prevent
 *    the blank/loading frame flash between incoming LLM stream tokens.
 * 2. Intercepts `codeFence` and `codeBlock` AST nodes via [markdownComponents].
 * 3. Gracefully extracts language and code even during unclosed code fence generation.
 * 4. Renders streaming code via [StreamingCodeBlock] which utilizes span-transfer preservation and
 *    debounced background highlighting to deliver zero-strobe syntax styling.
 */
@Composable
fun StreamingMarkdown(
    content: String,
    modifier: Modifier = Modifier,
    appearanceSettings: AppearanceSettings = LocalAppearanceSettings.current,
    fallbackLanguage: String? = null,
    isSnippetSaved: ((code: String) -> Boolean)? = null,
    onSaveToNotebook: ((code: String, language: String?) -> Unit)? = null,
    onOpenInEditor: ((code: String, language: String?) -> Unit)? = null,
    canRunLanguage: ((language: String) -> Boolean)? = null,
    onRunCode: ((code: String, language: String) -> Unit)? = null,
    onExportImage: ((code: String, language: String?) -> Unit)? = null,
    onShowSnackbar: ((message: String) -> Unit)? = null,
) {
    val markdownState = rememberMarkdownState(content, retainState = true)

    Markdown(
        markdownState = markdownState,
        modifier = modifier,
        colors = markdownColor(),
        typography =
            markdownTypography(
                h1 = MaterialTheme.typography.titleLarge,
                h2 = MaterialTheme.typography.titleMedium,
                h3 = MaterialTheme.typography.titleSmall,
                h4 = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                h5 = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                h6 = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                text = MaterialTheme.typography.bodyMedium,
                paragraph = MaterialTheme.typography.bodyMedium,
            ),
        components =
            markdownComponents(
                codeBlock = { cb ->
                    val code = extractCodeBlockInfo(cb.content, cb.node)
                    CodeBlockContainer(
                        code = code,
                        language = fallbackLanguage ?: "text",
                        appearanceSettings = appearanceSettings,
                        isSnippetSaved = isSnippetSaved,
                        onSaveToNotebook = onSaveToNotebook,
                        onOpenInEditor = onOpenInEditor,
                        canRunLanguage = canRunLanguage,
                        onRunCode = onRunCode,
                        onExportImage = onExportImage,
                        onShowSnackbar = onShowSnackbar,
                    )
                },
                codeFence = { cf ->
                    val (lang, code) = extractCodeFenceInfo(cf.content, cf.node)
                    val resolvedLang = lang.ifBlank { fallbackLanguage ?: "text" }
                    CodeBlockContainer(
                        code = code,
                        language = resolvedLang,
                        appearanceSettings = appearanceSettings,
                        isSnippetSaved = isSnippetSaved,
                        onSaveToNotebook = onSaveToNotebook,
                        onOpenInEditor = onOpenInEditor,
                        canRunLanguage = canRunLanguage,
                        onRunCode = onRunCode,
                        onExportImage = onExportImage,
                        onShowSnackbar = onShowSnackbar,
                    )
                },
            ),
    )
}

@Composable
private fun CodeBlockContainer(
    code: String,
    language: String,
    appearanceSettings: AppearanceSettings,
    isSnippetSaved: ((code: String) -> Boolean)?,
    onSaveToNotebook: ((code: String, language: String?) -> Unit)?,
    onOpenInEditor: ((code: String, language: String?) -> Unit)?,
    canRunLanguage: ((language: String) -> Boolean)?,
    onRunCode: ((code: String, language: String) -> Unit)?,
    onExportImage: ((code: String, language: String?) -> Unit)?,
    onShowSnackbar: ((message: String) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()

    val hasActionCallbacks =
        onSaveToNotebook != null || onOpenInEditor != null || onRunCode != null || onExportImage != null
    val actions: (@Composable RowScope.(onCopy: () -> Unit) -> Unit)? =
        if (code.isNotBlank() && hasActionCallbacks) {
            { onCopy ->
                val actionButtonContainerSize: Dp = 32.dp
                val actionButtonIconSize: Dp = 20.dp

                if (onRunCode != null && canRunLanguage?.invoke(language) == true) {
                    IconButton(
                        onClick = { onRunCode(code, language) },
                        modifier = Modifier.size(actionButtonContainerSize),
                    ) {
                        Icon(
                            painter = painterResource(DesignR.drawable.play_arrow_24dp),
                            contentDescription = "Run code snippet",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(actionButtonIconSize),
                        )
                    }
                }

                if (onSaveToNotebook != null) {
                    val isSaved = isSnippetSaved?.invoke(code) == true
                    IconButton(
                        onClick = { onSaveToNotebook(code, language.ifBlank { null }) },
                        modifier = Modifier.size(actionButtonContainerSize),
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = if (isSaved) "Saved to Notebook" else "Save to Notebook",
                            tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(actionButtonIconSize),
                        )
                    }
                }

                if (onOpenInEditor != null) {
                    IconButton(
                        onClick = { onOpenInEditor(code, language.ifBlank { null }) },
                        modifier = Modifier.size(actionButtonContainerSize),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Open in Editor",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(actionButtonIconSize),
                        )
                    }
                }

                if (onExportImage != null) {
                    IconButton(
                        onClick = { onExportImage(code, language.ifBlank { null }) },
                        modifier = Modifier.size(actionButtonContainerSize),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Export snippet",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(actionButtonIconSize),
                        )
                    }
                }

                IconButton(
                    onClick = { onCopy.invoke() },
                    modifier = Modifier.size(actionButtonContainerSize),
                ) {
                    Icon(
                        painter = painterResource(DesignR.drawable.content_copy_24dp),
                        contentDescription = "Copy Code Block",
                        modifier = Modifier.size(actionButtonIconSize),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            null
        }

    StreamingCodeBlock(
        code = code.ifEmpty { "// ..." },
        language = language.ifEmpty { "text" },
        appearanceSettings = appearanceSettings,
        actions = actions,
        onCopyClick =
            if (onShowSnackbar != null) {
                { copiedCode ->
                    coroutineScope.launch {
                        clipboard.setClipEntry(
                            ClipEntry(ClipData.newPlainText("Code", copiedCode)),
                        )
                    }
                    onShowSnackbar("Copied to clipboard")
                }
            } else {
                null
            },
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
    )
}

/**
 * Extracts the language identifier and raw code from a markdown code fence AST node.
 * Gracefully handles unclosed fences while LLM tokens are streaming in real-time.
 */
internal fun extractCodeFenceInfo(
    content: String,
    node: ASTNode,
): Pair<String, String> {
    var language = ""
    var fenceEndNode: ASTNode? = null

    fun findNodes(current: ASTNode) {
        if (current.type == MarkdownTokenTypes.FENCE_LANG && language.isEmpty()) {
            val endOffset = minOf(current.endOffset, content.length)
            if (current.startOffset < endOffset) {
                language = content.substring(current.startOffset, endOffset).trim()
            }
        }
        if (current.type == MarkdownTokenTypes.CODE_FENCE_END) {
            fenceEndNode = current
        }
        for (child in current.children) {
            findNodes(child)
        }
    }

    findNodes(node)

    val nodeStart = minOf(node.startOffset, content.length)
    val nodeEnd = minOf(node.endOffset, content.length)

    // Skip the opening fence line (e.g., "```kotlin\n")
    val firstNewline = content.indexOf('\n', startIndex = nodeStart)
    val start =
        if (firstNewline != -1 && firstNewline < nodeEnd) {
            firstNewline + 1
        } else {
            nodeStart
        }

    // Gracefully handle unclosed fence during live token streaming:
    // If fenceEndNode is null, read all the way to node.endOffset
    val end = fenceEndNode?.let { minOf(it.startOffset, content.length) } ?: nodeEnd

    val rawCode =
        if (start <= end && end <= content.length) {
            content.substring(start, end)
        } else if (nodeStart <= nodeEnd && nodeEnd <= content.length) {
            content.substring(nodeStart, nodeEnd)
        } else {
            ""
        }

    return Pair(language, rawCode.trimEnd())
}

/**
 * Extracts raw code from an indented code block AST node.
 */
internal fun extractCodeBlockInfo(
    content: String,
    node: ASTNode,
): String {
    val nodeStart = minOf(node.startOffset, content.length)
    val nodeEnd = minOf(node.endOffset, content.length)
    return if (nodeStart <= nodeEnd && nodeEnd <= content.length) {
        content.substring(nodeStart, nodeEnd).trimEnd()
    } else {
        ""
    }
}
