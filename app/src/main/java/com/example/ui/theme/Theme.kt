package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalAcasTheme = staticCompositionLocalOf { AcasAppThemes.first() }

private fun buildColorScheme(palette: AcasAppThemePalette) = if (palette.isDark) {
    darkColorScheme(
        primary = palette.accentPrimary,
        onPrimary = palette.onAccent,
        primaryContainer = palette.accentContainer,
        onPrimaryContainer = palette.accentBright,
        secondary = palette.secondary,
        onSecondary = palette.bgMid,
        secondaryContainer = palette.surfaceContainer,
        onSecondaryContainer = palette.secondary,
        tertiary = palette.tertiary,
        onTertiary = palette.bgMid,
        tertiaryContainer = palette.surfaceContainer,
        onTertiaryContainer = palette.tertiary,
        background = palette.bgMid,
        onBackground = palette.textPrimary,
        surface = palette.surface,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.surfaceContainer,
        onSurfaceVariant = palette.textSecondary,
        surfaceContainerLowest = palette.bgDeep,
        surfaceContainerLow = palette.surface,
        surfaceContainer = palette.surfaceContainer,
        surfaceContainerHigh = palette.surfaceHigh,
        surfaceContainerHighest = palette.surfaceHighest,
        outline = palette.outline,
        outlineVariant = palette.outlineSubtle,
        error = palette.danger,
        onError = palette.textPrimary,
        errorContainer = palette.surfaceContainer,
        onErrorContainer = palette.danger
    )
} else {
    lightColorScheme(
        primary = palette.accentPrimary,
        onPrimary = palette.onAccent,
        primaryContainer = palette.accentContainer,
        onPrimaryContainer = palette.accentBright,
        secondary = palette.secondary,
        onSecondary = palette.surface,
        secondaryContainer = palette.surfaceContainer,
        onSecondaryContainer = palette.secondary,
        tertiary = palette.tertiary,
        onTertiary = palette.surface,
        tertiaryContainer = palette.surfaceContainer,
        onTertiaryContainer = palette.tertiary,
        background = palette.bgMid,
        onBackground = palette.textPrimary,
        surface = palette.surface,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.surfaceContainer,
        onSurfaceVariant = palette.textSecondary,
        surfaceContainerLowest = palette.surface,
        surfaceContainerLow = palette.surfaceContainer,
        surfaceContainer = palette.surfaceContainer,
        surfaceContainerHigh = palette.surfaceHigh,
        surfaceContainerHighest = palette.surfaceHighest,
        outline = palette.outline,
        outlineVariant = palette.outlineSubtle,
        error = palette.danger,
        onError = palette.surface,
        errorContainer = palette.surfaceContainer,
        onErrorContainer = palette.danger
    )
}

private val AcasExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AcasMobileTheme(
    appThemeId: String = "warm_obsidian",
    fontChoice: AcasFontChoice = AcasFontChoice.MONA_SANS,
    content: @Composable () -> Unit
) {
    val palette = appThemeById(appThemeId)
    CompositionLocalProvider(LocalAcasTheme provides palette) {
        MaterialTheme(
            colorScheme = buildColorScheme(palette),
            typography = buildAcasTypography(fontChoice),
            shapes = AcasExpressiveShapes,
            content = content
        )
    }
}
