package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val FlatVrDarkColorScheme = darkColorScheme(
    primary = LeftCyan,
    onPrimary = ObsidianBg,
    primaryContainer = LeftCyanContainer,
    onPrimaryContainer = LeftCyanOnContainer,
    secondary = RightCoral,
    onSecondary = ObsidianBg,
    secondaryContainer = RightCoralContainer,
    onSecondaryContainer = RightCoralOnContainer,
    tertiary = SoftIndigo,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = InkPrimary,
    surface = MidnightSurface,
    onSurface = InkPrimary,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = ElevatedSlate,
    surfaceContainerHigh = HighSlate,
    surfaceContainerHighest = HairlineBorder,
    outline = HairlineBorder,
    outlineVariant = Color(0xFF1F2838),
    error = ErrorCrimson,
    onError = ObsidianBg
)

private val FlatVrShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FlatVrTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FlatVrDarkColorScheme,
        typography = AppTypography,
        shapes = FlatVrShapes,
        content = content
    )
}
