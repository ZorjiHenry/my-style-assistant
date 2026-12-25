package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AtelierColorScheme = darkColorScheme(
    primary = AtelierGold,
    onPrimary = AtelierGoldDark,
    primaryContainer = AtelierGoldContainer,
    onPrimaryContainer = AtelierIvory,
    secondary = AtelierOlive,
    onSecondary = AtelierIvory,
    secondaryContainer = AtelierPanelElevated,
    onSecondaryContainer = AtelierIvory,
    tertiary = AtelierNoticeText,
    onTertiary = AtelierGoldDark,
    background = AtelierObsidian,
    onBackground = AtelierIvory,
    surface = AtelierPanel,
    onSurface = AtelierIvory,
    surfaceVariant = AtelierPanelElevated,
    onSurfaceVariant = AtelierMuted,
    surfaceContainerLowest = AtelierInputBg,
    surfaceContainerLow = AtelierCardInner,
    surfaceContainer = AtelierPanel,
    surfaceContainerHigh = AtelierPanelElevated,
    surfaceContainerHighest = AtelierGoldContainer,
    outline = AtelierLine,
    outlineVariant = AtelierLineSubtle,
    error = AtelierDanger,
    onError = AtelierGoldDark,
    errorContainer = AtelierDangerContainer,
    onErrorContainer = AtelierDanger
)

val AtelierShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(15.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AtelierTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AtelierColorScheme,
        typography = AtelierTypography,
        shapes = AtelierShapes,
        content = content
    )
}
