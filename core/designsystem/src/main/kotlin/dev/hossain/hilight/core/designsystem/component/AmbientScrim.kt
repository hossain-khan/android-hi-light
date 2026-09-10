package dev.hossain.hilight.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Applies an atmospheric radial gradient lighting effect at the top-center.
 *
 * NOTE: Per design guidelines, when used with [androidx.compose.material3.Card],
 * apply this modifier to the card's inner container (Row/Column/Box), NOT the outer Card,
 * because Card paints containerColor on its internal surface.
 *
 * @param color Color of the radial glow (defaults to [MaterialTheme.colorScheme.primary]).
 * @param alpha Peak opacity at top-center (defaults to 0.12f, within the 10%-15% guideline).
 * @param centerRatio Relative center coordinates (defaults to top-center (0.5f, 0f)).
 * @param radiusMultiplier Multiplier applied to the maximum dimension for the gradient falloff.
 */
fun Modifier.ambientRadialScrim(
    color: Color? = null,
    alpha: Float = 0.12f,
    centerRatio: Offset = Offset(0.5f, 0f),
    radiusMultiplier: Float = 0.85f,
): Modifier =
    drawBehind {
        val glowColor = color ?: Color.Unspecified
        if (glowColor == Color.Unspecified) return@drawBehind

        val center = Offset(size.width * centerRatio.x, size.height * centerRatio.y)
        val radius = size.maxDimension * radiusMultiplier
        drawRect(
            brush =
                Brush.radialGradient(
                    colors =
                        listOf(
                            glowColor.copy(alpha = alpha),
                            Color.Transparent,
                        ),
                    center = center,
                    radius = radius,
                ),
        )
    }

/**
 * Composable container wrapping content with an ambient radial scrim.
 */
@Composable
fun AmbientScrimBox(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    alpha: Float = 0.12f,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.ambientRadialScrim(color = color, alpha = alpha),
        content = content,
    )
}
