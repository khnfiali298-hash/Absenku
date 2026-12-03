package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ShojiDarkColorScheme = darkColorScheme(
    primary = Emerald500,
    onPrimary = PitchBlack,
    primaryContainer = Emerald700.copy(alpha = 0.35f),
    onPrimaryContainer = Emerald300,
    secondary = Blue400,
    onSecondary = PitchBlack,
    secondaryContainer = ShojiSurfaceElevated,
    onSecondaryContainer = Blue100,
    tertiary = Amber500,
    onTertiary = PitchBlack,
    background = PitchBlack,
    onBackground = Slate100,
    surface = ShojiSurface,
    onSurface = Slate100,
    surfaceVariant = ShojiSurfaceElevated,
    onSurfaceVariant = Slate300,
    outline = ShojiWoodBorder,
    outlineVariant = ShojiWoodMuted,
    error = Rose500,
    onError = Color.White,
    errorContainer = Color(0xFF4C0519),
    onErrorContainer = Rose100
)

val AbsenKuShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AbsenKuTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ShojiDarkColorScheme,
        typography = Typography,
        shapes = AbsenKuShapes,
        content = content
    )
}
