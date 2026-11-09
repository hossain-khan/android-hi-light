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
import androidx.compose.ui.graphics.luminance

/**
 * Applies an atmospheric radial gradient lighting effect at the top-center using a color provider.
 *
 * Reading [colorProvider] inside the draw phase avoids composition invalidations when animating
 * or frequently updating the ambient scrim color.
 *
 * @param colorProvider Lambda providing the color of the radial glow on each draw pass.
 * @param alpha Peak opacity at top-center. If null, automatically resolves based on token luminance.
 * @param centerRatio Relative center coordinates (defaults to top-center (0.5f, 0f)).
 * @param radiusMultiplier Multiplier applied to the maximum dimension for the gradient falloff.
 */
fun Modifier.ambientRadialScrim(
    colorProvider: () -> Color,
    alpha: Float? = null,
    centerRatio: Offset = Offset(0.5f, 0f),
    radiusMultiplier: Float = 0.85f,
): Modifier =
    drawBehind {
        val glowColor = colorProvider()
        if (glowColor == Color.Unspecified) return@drawBehind

        val resolvedAlpha = alpha ?: if (glowColor.luminance() > 0.4f) 0.12f else 0.08f
        val center = Offset(size.width * centerRatio.x, size.height * centerRatio.y)
        val radius = size.maxDimension * radiusMultiplier
        drawRect(
            brush =
                Brush.radialGradient(
                    colors =
                        listOf(
                            glowColor.copy(alpha = resolvedAlpha),
                            Color.Transparent,
                        ),
                    center = center,
                    radius = radius,
                ),
        )
    }

/**
 * Applies an atmospheric radial gradient lighting effect at the top-center.
 *
 * Automatically calibrates glow opacity between light and dark modes:
 * - On dark surfaces (luminous pastel tokens, luminance > 0.4), applies a radiant ~12% alpha glow.
 * - On light surfaces (deep/saturated tokens, luminance <= 0.4), applies a soft ~8% watercolor wash.
 *
 * NOTE: Per design guidelines, when used with [androidx.compose.material3.Card],
 * apply this modifier to the card's inner container (Row/Column/Box), NOT the outer Card,
 * because Card paints containerColor on its internal surface.
 *
 * @param color Color of the radial glow (defaults to [MaterialTheme.colorScheme.primary]).
 * @param alpha Peak opacity at top-center. If null, automatically resolves based on token luminance.
 * @param centerRatio Relative center coordinates (defaults to top-center (0.5f, 0f)).
 * @param radiusMultiplier Multiplier applied to the maximum dimension for the gradient falloff.
 */
fun Modifier.ambientRadialScrim(
    color: Color? = null,
    alpha: Float? = null,
    centerRatio: Offset = Offset(0.5f, 0f),
    radiusMultiplier: Float = 0.85f,
): Modifier =
    ambientRadialScrim(
        colorProvider = { color ?: Color.Unspecified },
        alpha = alpha,
        centerRatio = centerRatio,
        radiusMultiplier = radiusMultiplier,
    )

/**
 * Composable container wrapping content with an ambient radial scrim.
 */
@Composable
fun AmbientScrimBox(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    alpha: Float? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.ambientRadialScrim(color = color, alpha = alpha),
        content = content,
    )
}
