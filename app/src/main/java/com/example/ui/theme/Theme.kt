package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val JavaCraftDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = ObsidianBg,
    primaryContainer = EmeraldSoftBg,
    onPrimaryContainer = EmeraldBright,
    secondary = EmeraldBright,
    onSecondary = ObsidianBg,
    secondaryContainer = ObsidianSurfaceElevated,
    onSecondaryContainer = LabelLight,
    tertiary = InfoCyan,
    onTertiary = ObsidianBg,
    tertiaryContainer = InfoCyanBg,
    onTertiaryContainer = InfoCyan,
    background = ObsidianBg,
    onBackground = LabelLight,
    surface = ObsidianSurface,
    onSurface = LabelLight,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = LabelMuted,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutline.copy(alpha = 0.6f),
    error = ErrorCrimson,
    onError = LabelLight,
    errorContainer = ErrorCrimsonBg,
    onErrorContainer = ErrorCrimson,
)

val JavaCraftShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun JavaCraftTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = JavaCraftDarkColorScheme,
        typography = JavaCraftTypography,
        shapes = JavaCraftShapes,
        content = content,
    )
}
