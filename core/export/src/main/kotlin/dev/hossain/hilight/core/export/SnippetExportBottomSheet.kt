package dev.hossain.hilight.core.export

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.hossain.hilight.core.highlight.provider.LocalAppearanceSettings
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.model.AppearanceSettings
import kotlinx.coroutines.launch
import dev.hossain.hilight.core.designsystem.R as DesignSystemR

@Composable
private fun LineFocusControls(
    startLineInput: String,
    endLineInput: String,
    highlightLinesInput: String,
    totalLines: Int,
    onStartLineChange: (String) -> Unit,
    onEndLineChange: (String) -> Unit,
    onHighlightLinesChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = startLineInput,
                onValueChange = onStartLineChange,
                label = { Text("Start line") },
                placeholder = { Text("1") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = endLineInput,
                onValueChange = onEndLineChange,
                label = { Text("End line") },
                placeholder = { Text(totalLines.toString()) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
        }
        OutlinedTextField(
            value = highlightLinesInput,
            onValueChange = onHighlightLinesChange,
            label = { Text("Highlight lines") },
            placeholder = { Text("e.g. 3, 5-7") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Modal bottom sheet presenting a live preview of the styled snippet image card
 * along with customization controls (background gradient, syntax theme, padding, line numbers).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnippetExportBottomSheet(
    code: String,
    language: String,
    title: String?,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    initialThemeId: String = "atom-one-dark",
    initialShowLineNumbers: Boolean = true,
    appearanceSettings: AppearanceSettings = LocalAppearanceSettings.current,
    onExportGist: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()

    val totalLines = remember(code) { code.lines().size.coerceAtLeast(1) }
    var showLineControls by remember { mutableStateOf(false) }
    var startLineInput by remember { mutableStateOf("") }
    var endLineInput by remember { mutableStateOf("") }
    var highlightLinesInput by remember { mutableStateOf("") }

    var config by remember {
        mutableStateOf(
            ExportConfig(
                background = ExportBackground.BREEZE,
                themeId = initialThemeId,
                paddingDp = 24,
                showLineNumbers = initialShowLineNumbers,
                showTitleBar = false,
                showWindowControls = true,
                showTitle = !title.isNullOrBlank(),
                showLanguage = true,
            ),
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Pinned Header
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Export Snippet as Image",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                IconButton(onClick = onDismissRequest) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            // Scrollable Content
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Live Preview Card (attached to graphicsLayer for export)
                val cardWidth = rememberExportCardWidth(code = code, config = config)
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .width(cardWidth)
                                .drawWithContent {
                                    graphicsLayer.record {
                                        this@drawWithContent.drawContent()
                                    }
                                    drawLayer(graphicsLayer)
                                },
                    ) {
                        ExportableSnippetCard(
                            code = code,
                            language = language,
                            title = title,
                            config = config,
                            cardWidth = cardWidth,
                            appearanceSettings = appearanceSettings,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                // Customization: Background Gradients
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Background Style",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ExportBackground.entries.forEach { bg ->
                            FilterChip(
                                selected = config.background == bg,
                                onClick = { config = config.copy(background = bg) },
                                leadingIcon = {
                                    if (bg.isTransparent) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .border(
                                                        width = 1.dp,
                                                        color = MaterialTheme.colorScheme.outline,
                                                        shape = CircleShape,
                                                    ),
                                        )
                                    } else {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(bg.brush),
                                        )
                                    }
                                },
                                label = { Text(bg.displayName) },
                            )
                        }
                    }
                }

                // Customization: Syntax Highlighting Theme
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Syntax Theme",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HiLightThemeRegistry.themes.forEach { theme ->
                            FilterChip(
                                selected = config.themeId == theme.id,
                                onClick = { config = config.copy(themeId = theme.id) },
                                label = { Text(theme.displayName) },
                            )
                        }
                    }
                }

                // Customization: Card Padding
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Card Padding",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val paddingOptions = listOf(16 to "Compact", 24 to "Standard", 32 to "Spacious")
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        paddingOptions.forEachIndexed { index, (padding, label) ->
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = paddingOptions.size),
                                onClick = { config = config.copy(paddingDp = padding) },
                                selected = config.paddingDp == padding,
                                label = { Text(label) },
                            )
                        }
                    }
                }

                // Customization: Display Elements
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Display Elements",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = config.showTitleBar,
                            onClick = { config = config.copy(showTitleBar = !config.showTitleBar) },
                            label = { Text("Title Bar") },
                        )
                        FilterChip(
                            selected = config.showLineNumbers,
                            onClick = { config = config.copy(showLineNumbers = !config.showLineNumbers) },
                            label = { Text("Line Numbers") },
                        )
                        FilterChip(
                            selected = config.showLanguage,
                            onClick = { config = config.copy(showLanguage = !config.showLanguage) },
                            label = { Text("Language") },
                        )
                        if (totalLines > 1) {
                            FilterChip(
                                selected = showLineControls,
                                onClick = {
                                    val nextVisible = !showLineControls
                                    showLineControls = nextVisible
                                    if (!nextVisible) {
                                        startLineInput = ""
                                        endLineInput = ""
                                        highlightLinesInput = ""
                                        config = config.copy(lineRange = null, highlightedLines = emptySet())
                                    }
                                },
                                label = { Text("Focus Lines") },
                            )
                        }
                        if (config.showTitleBar) {
                            FilterChip(
                                selected = config.showWindowControls,
                                onClick = { config = config.copy(showWindowControls = !config.showWindowControls) },
                                label = { Text("Window Dots") },
                            )
                        }
                    }
                }

                // Customization: Line Range Crop & Focus Highlighting
                AnimatedVisibility(visible = showLineControls && totalLines > 1) {
                    LineFocusControls(
                        startLineInput = startLineInput,
                        endLineInput = endLineInput,
                        highlightLinesInput = highlightLinesInput,
                        totalLines = totalLines,
                        onStartLineChange = { value ->
                            if (value.all(Char::isDigit)) {
                                startLineInput = value
                                config =
                                    config.copy(
                                        lineRange = parseLineRange(value, endLineInput, totalLines),
                                    )
                            }
                        },
                        onEndLineChange = { value ->
                            if (value.all(Char::isDigit)) {
                                endLineInput = value
                                config =
                                    config.copy(
                                        lineRange = parseLineRange(startLineInput, value, totalLines),
                                    )
                            }
                        },
                        onHighlightLinesChange = { value ->
                            highlightLinesInput = value
                            config =
                                config.copy(
                                    highlightedLines = parseLineSelection(value, totalLines),
                                )
                        },
                    )
                }

                Spacer(Modifier.height(8.dp))
            }

            // Docked Bottom Actions
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 3.dp,
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Save to Device Gallery
                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                                    val filename = "Snippet_${System.currentTimeMillis()}.png"
                                    val saved = SnippetImageExporter.saveBitmapToPictures(context, bitmap, filename)
                                    if (saved) {
                                        Toast.makeText(context, "Saved to Pictures/Snippet", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Failed to save image", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                painter = painterResource(DesignSystemR.drawable.save_24dp),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Save Image")
                        }

                        // Share Image
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                                    val uri =
                                        SnippetImageExporter.saveBitmapToCache(
                                            context = context,
                                            bitmap = bitmap,
                                            filename = "snippet_${System.currentTimeMillis()}.png",
                                        )
                                    SnippetImageExporter.shareImage(context, uri, title)
                                    onDismissRequest()
                                }
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Share")
                        }
                    }

                    if (onExportGist != null) {
                        OutlinedButton(
                            onClick = {
                                onDismissRequest()
                                onExportGist()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(
                                painter = painterResource(DesignSystemR.drawable.ic_github_gist_24dp),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Export as GitHub Gist")
                        }
                    }
                }
            }
        }
    }
}
