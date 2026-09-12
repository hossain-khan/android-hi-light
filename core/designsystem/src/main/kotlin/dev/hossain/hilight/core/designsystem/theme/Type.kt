package dev.hossain.hilight.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val defaultTypography = Typography()

val HiLightTypography =
    Typography(
        displayLarge =
            defaultTypography.displayLarge.copy(
                fontWeight = FontWeight.Bold,
            ),
        displayMedium =
            defaultTypography.displayMedium.copy(
                fontWeight = FontWeight.Bold,
            ),
        displaySmall =
            defaultTypography.displaySmall.copy(
                fontWeight = FontWeight.Bold,
            ),
        headlineLarge =
            defaultTypography.headlineLarge.copy(
                fontWeight = FontWeight.ExtraBold,
            ),
        headlineMedium =
            defaultTypography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
            ),
        headlineSmall =
            defaultTypography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
            ),
        titleLarge =
            defaultTypography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
            ),
        titleMedium =
            defaultTypography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
            ),
        titleSmall =
            defaultTypography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
            ),
        bodyLarge =
            defaultTypography.bodyLarge.copy(
                fontWeight = FontWeight.Normal,
            ),
        bodyMedium =
            defaultTypography.bodyMedium.copy(
                fontWeight = FontWeight.Normal,
            ),
        bodySmall =
            defaultTypography.bodySmall.copy(
                fontWeight = FontWeight.Normal,
            ),
        labelLarge =
            defaultTypography.labelLarge.copy(
                fontWeight = FontWeight.Medium,
            ),
        labelMedium =
            defaultTypography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
            ),
        labelSmall =
            defaultTypography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp,
            ),
    )

/**
 * Extended typography styles specific to HiLight code displays.
 */
val MonospaceCodeStyle =
    TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
    )

/**
 * Resolves a monospace font family name string from user appearance settings
 * to a Compose [FontFamily].
 */
fun resolveMonospaceFontFamily(family: String): FontFamily =
    when (family.lowercase()) {
        "monospace", "default" -> FontFamily.Monospace
        "sans-serif" -> FontFamily.SansSerif
        "serif" -> FontFamily.Serif
        "cursive" -> FontFamily.Cursive
        else -> FontFamily.Monospace
    }
