package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PlayPulseCleanColorScheme = lightColorScheme(
    primary = GoogleBlue,
    onPrimary = Color.White,
    primaryContainer = GoogleBlueSoft,
    onPrimaryContainer = GoogleBlue,
    secondary = InkPrimary,
    onSecondary = Color.White,
    secondaryContainer = CleanSurfaceAlt,
    onSecondaryContainer = InkPrimary,
    tertiary = GoogleGreen,
    onTertiary = Color.White,
    tertiaryContainer = GoogleGreenSoft,
    onTertiaryContainer = GoogleGreen,
    background = CleanBackground,
    onBackground = InkPrimary,
    surface = CleanSurface,
    onSurface = InkPrimary,
    surfaceVariant = CleanSurfaceAlt,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = CleanSurface,
    surfaceContainerLow = CleanBackground,
    surfaceContainer = CleanSurface,
    surfaceContainerHigh = CleanSurfaceAlt,
    outline = CleanDivider,
    outlineVariant = CleanDivider,
    error = GoogleRed,
    onError = Color.White
)

val PlayPulseShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun PlayPulseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PlayPulseCleanColorScheme,
        typography = PlayPulseTypography,
        shapes = PlayPulseShapes,
        content = content
    )
}
