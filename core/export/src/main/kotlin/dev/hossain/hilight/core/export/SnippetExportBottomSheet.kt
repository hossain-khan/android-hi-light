package dev.hossain.hilight.core.export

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.hossain.hilight.core.highlight.provider.LocalAppearanceSettings
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.model.AppearanceSettings
import kotlinx.coroutines.launch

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

    var config by remember {
        mutableStateOf(
            ExportConfig(
                background = ExportBackground.BREEZE,
                themeId = initialThemeId,
                paddingDp = 24,
                showLineNumbers = initialShowLineNumbers,
                showTitleBar = false,
                showWindowControls = true,
                showWatermark = false,
                showTitle = !title.isNullOrBlank(),
                showLanguage = true,
                showCopyButton = false,
            ),
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 32.dp)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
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

            // Live Preview Card (attached to graphicsLayer for export)
            //
            // ARCHITECTURAL PATTERN: Decoupling Viewport Constraints from Offscreen Capture
            //
            // 1. Natural Sizing: `cardWidth` calculates the unconstrained width needed to render
            //    the longest code line without horizontal scrolling or clipping.
            // 2. Outer Viewport: The outer Box uses `horizontalScroll(rememberScrollState())` inside
            //    the phone's modal sheet. This allows users on mobile screens (~360dp–412dp) to
            //    smoothly inspect wide cards (e.g. 600dp–800dp) before sharing.
            // 3. Inner Capture Layer: The inner Box enforces `Modifier.width(cardWidth)`. Because
            //    Compose's `GraphicsLayer.record` captures the full measured layout dimensions of
            //    the composable it decorates, calling `graphicsLayer.toImageBitmap()` captures the
            //    complete, high-resolution code card without truncating long lines.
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
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = config.paddingDp == 16,
                        onClick = { config = config.copy(paddingDp = 16) },
                        label = { Text("Compact") },
                    )
                    FilterChip(
                        selected = config.paddingDp == 24,
                        onClick = { config = config.copy(paddingDp = 24) },
                        label = { Text("Standard") },
                    )
                    FilterChip(
                        selected = config.paddingDp == 32,
                        onClick = { config = config.copy(paddingDp = 32) },
                        label = { Text("Spacious") },
                    )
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
                        selected = config.showWatermark,
                        onClick = { config = config.copy(showWatermark = !config.showWatermark) },
                        label = { Text("Branding") },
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
                    FilterChip(
                        selected = config.showCopyButton,
                        onClick = { config = config.copy(showCopyButton = !config.showCopyButton) },
                        label = { Text("Copy Button") },
                    )
                    if (config.showTitleBar) {
                        FilterChip(
                            selected = config.showWindowControls,
                            onClick = { config = config.copy(showWindowControls = !config.showWindowControls) },
                            label = { Text("Window Dots") },
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Action: Share Image
            Button(
                onClick = {
                    coroutineScope.launch {
                        val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                        val uri =
                            SnippetImageExporter.saveBitmapToCache(
                                context = context,
                                bitmap = bitmap,
                                filename = "hilight_snippet_${System.currentTimeMillis()}.png",
                            )
                        SnippetImageExporter.shareImage(context, uri, title)
                        onDismissRequest()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Share Image")
            }

            if (onExportGist != null) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onDismissRequest()
                        onExportGist()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        painter = painterResource(dev.hossain.hilight.core.designsystem.R.drawable.ic_github_gist_24dp),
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
