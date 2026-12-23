package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorMixHigh = androidx.compose.ui.graphics.Color(0xFF2B3040)

private val KstDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBackground,
    primaryContainer = ChampagneGoldDeep,
    onPrimaryContainer = IvoryText,
    secondary = KstRed,
    onSecondary = IvoryText,
    secondaryContainer = KstRedSoft,
    onSecondaryContainer = IvoryText,
    tertiary = ChampagneGoldBright,
    onTertiary = ObsidianBackground,
    background = ObsidianBackground,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ColorMixHigh,
    outline = ObsidianBorder,
    outlineVariant = GoldBorderSubtle,
    error = KstRedBright,
    onError = IvoryText
)

val KstShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KstFoodsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KstDarkColorScheme,
        typography = Typography,
        shapes = KstShapes,
        content = content
    )
}
