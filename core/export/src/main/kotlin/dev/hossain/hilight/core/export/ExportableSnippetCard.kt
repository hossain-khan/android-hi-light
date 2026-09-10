package dev.hossain.hilight.core.export

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hossain.hilight.core.designsystem.component.LanguageChip
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.model.AppearanceSettings

// Window control dot colors (macOS style)
private val DOT_RED = Color(0xFFFF5F56)
private val DOT_YELLOW = Color(0xFFFFBD2E)
private val DOT_GREEN = Color(0xFF27C93F)

/**
 * A styled, self-contained snippet card inspired by Carbon and Ray.so.
 *
 * Designed to be captured into a bitmap via [androidx.compose.ui.graphics.layer.GraphicsLayer].
 */
@Composable
fun ExportableSnippetCard(
    code: String,
    language: String,
    title: String?,
    config: ExportConfig,
    modifier: Modifier = Modifier,
    prebuiltHighlight: AnnotatedString? = null,
) {
    val resolvedTheme =
        remember(config.themeId) {
            HiLightThemeRegistry.resolve(config.themeId)
        }

    val appearanceSettings =
        remember(config.showLineNumbers) {
            AppearanceSettings.Default.copy(
                showLineNumbers = config.showLineNumbers,
                fontSize = 13,
                softWrap = false,
            )
        }

    // Outer gradient container
    Box(
        modifier =
            modifier
                .background(
                    brush = config.background.brush,
                    shape = RoundedCornerShape(20.dp),
                ).padding(config.paddingDp.dp),
    ) {
        // Inner card with window frame and code
        Card(
            shape = RoundedCornerShape(12.dp),
            colors =
                CardDefaults.cardColors(
                    containerColor = Color(0xFF1E1E2E),
                ),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                // Window title bar
                if (config.showWindowControls || (config.showTitle && !title.isNullOrBlank()) || language.isNotBlank()) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Left: Window dots
                        if (config.showWindowControls) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(DOT_RED),
                                )
                                Box(
                                    modifier =
                                        Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(DOT_YELLOW),
                                )
                                Box(
                                    modifier =
                                        Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(DOT_GREEN),
                                )
                            }
                        } else {
                            Spacer(Modifier.width(10.dp))
                        }

                        // Center: Title
                        if (config.showTitle && !title.isNullOrBlank()) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.75f),
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp),
                            )
                        } else {
                            Spacer(Modifier.width(10.dp))
                        }

                        Spacer(Modifier.width(10.dp))
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.08f),
                        thickness = 1.dp,
                    )
                }

                // Syntax-highlighted code block
                Box(
                    modifier = Modifier.padding(vertical = 4.dp),
                ) {
                    CodeBlock(
                        code = code,
                        language = language,
                        appearanceSettings = appearanceSettings,
                        highlightTheme = resolvedTheme,
                        prebuiltHighlight = prebuiltHighlight,
                    )
                }

                // Watermark footer
                if (config.showWatermark) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "HiLight • compose-highlight",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            fontFamily = FontFamily.Monospace,
                            color = Color.White.copy(alpha = 0.35f),
                        )
                    }
                }
            }
        }
    }
}

@dev.hossain.hilight.core.designsystem.theme.ThemePreviews
@Composable
private fun ExportableSnippetCardPreview() {
    dev.hossain.hilight.core.designsystem.theme.HiLightTheme {
        ExportableSnippetCard(
            code = "fun main() {\n    println(\"Hello, World!\")\n}",
            language = "kotlin",
            title = "MainActivity.kt",
            config = ExportConfig(),
        )
    }
}
