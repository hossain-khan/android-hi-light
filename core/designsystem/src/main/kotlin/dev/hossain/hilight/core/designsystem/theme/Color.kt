package dev.hossain.hilight.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Primary: Electric Violet / Indigo
val PrimaryLight = Color(0xFF5B4FE1)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFE3DFFF)
val OnPrimaryContainerLight = Color(0xFF160067)

val PrimaryDark = Color(0xFFC4C0FF)
val OnPrimaryDark = Color(0xFF2C19B2)
val PrimaryContainerDark = Color(0xFF4334C8)
val OnPrimaryContainerDark = Color(0xFFE3DFFF)

// Secondary: Cyan / Teal
val SecondaryLight = Color(0xFF006877)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFA1EFFF)
val OnSecondaryContainerLight = Color(0xFF001F25)

val SecondaryDark = Color(0xFF53D7F1)
val OnSecondaryDark = Color(0xFF00363F)
val SecondaryContainerDark = Color(0xFF004E5A)
val OnSecondaryContainerDark = Color(0xFFA1EFFF)

// Tertiary: Coral / Amber
val TertiaryLight = Color(0xFF904A44)
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFFFDAD6)
val OnTertiaryContainerLight = Color(0xFF3B0907)

val TertiaryDark = Color(0xFFFFB3AC)
val OnTertiaryDark = Color(0xFF561D1A)
val TertiaryContainerDark = Color(0xFF73332E)
val OnTertiaryContainerDark = Color(0xFFFFDAD6)

// Neutral & Surfaces - Expressive Dark First
val SurfaceDark = Color(0xFF121318)
val OnSurfaceDark = Color(0xFFE3E1E9)
val SurfaceVariantDark = Color(0xFF464554)
val OnSurfaceVariantDark = Color(0xFFC7C5D5)
val SurfaceContainerLowestDark = Color(0xFF0D0E13)
val SurfaceContainerLowDark = Color(0xFF1A1B21)
val SurfaceContainerDark = Color(0xFF1F1F26)
val SurfaceContainerHighDark = Color(0xFF292A30)
val SurfaceContainerHighestDark = Color(0xFF34343B)
val OutlineDark = Color(0xFF908F9F)
val OutlineVariantDark = Color(0xFF464554)

val SurfaceLight = Color(0xFFFBF8FF)
val OnSurfaceLight = Color(0xFF1B1B21)
val SurfaceVariantLight = Color(0xFFE4E1EE)
val OnSurfaceVariantLight = Color(0xFF464554)
val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFF5F2FC)
val SurfaceContainerLight = Color(0xFFEFECF6)
val SurfaceContainerHighLight = Color(0xFFEAE6F0)
val SurfaceContainerHighestLight = Color(0xFFE4E1EB)
val OutlineLight = Color(0xFF777685)
val OutlineVariantLight = Color(0xFFC7C5D5)

// High-contrast diff and diagnostic gutter marker tokens keyed to the code block surface
// (independent of app light/dark theme because users can pair a dark code theme with light mode).
val DiffAddedDark = Color(0xFF3FB950)
val DiffAddedLight = Color(0xFF1A7F37)
val DiffRemovedDark = Color(0xFFF85149)
val DiffRemovedLight = Color(0xFFCF222E)
val DiagnosticWarningDark = Color(0xFFE3B341)
val DiagnosticWarningLight = Color(0xFF9A6700)

val HiLightDarkColorScheme =
    darkColorScheme(
        primary = PrimaryDark,
        onPrimary = OnPrimaryDark,
        primaryContainer = PrimaryContainerDark,
        onPrimaryContainer = OnPrimaryContainerDark,
        secondary = SecondaryDark,
        onSecondary = OnSecondaryDark,
        secondaryContainer = SecondaryContainerDark,
        onSecondaryContainer = OnSecondaryContainerDark,
        tertiary = TertiaryDark,
        onTertiary = OnTertiaryDark,
        tertiaryContainer = TertiaryContainerDark,
        onTertiaryContainer = OnTertiaryContainerDark,
        surface = SurfaceDark,
        onSurface = OnSurfaceDark,
        surfaceVariant = SurfaceVariantDark,
        onSurfaceVariant = OnSurfaceVariantDark,
        surfaceContainerLowest = SurfaceContainerLowestDark,
        surfaceContainerLow = SurfaceContainerLowDark,
        surfaceContainer = SurfaceContainerDark,
        surfaceContainerHigh = SurfaceContainerHighDark,
        surfaceContainerHighest = SurfaceContainerHighestDark,
        outline = OutlineDark,
        outlineVariant = OutlineVariantDark,
    )

val HiLightLightColorScheme =
    lightColorScheme(
        primary = PrimaryLight,
        onPrimary = OnPrimaryLight,
        primaryContainer = PrimaryContainerLight,
        onPrimaryContainer = OnPrimaryContainerLight,
        secondary = SecondaryLight,
        onSecondary = OnSecondaryLight,
        secondaryContainer = SecondaryContainerLight,
        onSecondaryContainer = OnSecondaryContainerLight,
        tertiary = TertiaryLight,
        onTertiary = OnTertiaryLight,
        tertiaryContainer = TertiaryContainerLight,
        onTertiaryContainer = OnTertiaryContainerLight,
        surface = SurfaceLight,
        onSurface = OnSurfaceLight,
        surfaceVariant = SurfaceVariantLight,
        onSurfaceVariant = OnSurfaceVariantLight,
        surfaceContainerLowest = SurfaceContainerLowestLight,
        surfaceContainerLow = SurfaceContainerLowLight,
        surfaceContainer = SurfaceContainerLight,
        surfaceContainerHigh = SurfaceContainerHighLight,
        surfaceContainerHighest = SurfaceContainerHighestLight,
        outline = OutlineLight,
        outlineVariant = OutlineVariantLight,
    )
