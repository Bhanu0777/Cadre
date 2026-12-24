package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CadreDarkColorScheme = darkColorScheme(
    primary = PixelBlue,
    onPrimary = Color(0xFF062E6F),
    primaryContainer = PixelBlueContainer,
    onPrimaryContainer = Color(0xFFD3E3FD),
    secondary = PixelGreen,
    onSecondary = Color(0xFF072711),
    secondaryContainer = PixelGreenSoft,
    onSecondaryContainer = PixelGreen,
    tertiary = PixelWhite,
    onTertiary = PixelBlack,
    background = PixelBlack,
    onBackground = PixelWhite,
    surface = PixelSurface,
    onSurface = PixelWhite,
    surfaceVariant = PixelContainer,
    onSurfaceVariant = PixelSilver,
    surfaceContainerLowest = PixelBlack,
    surfaceContainerLow = PixelSurface,
    surfaceContainer = PixelContainer,
    surfaceContainerHigh = PixelContainerHigh,
    surfaceContainerHighest = PixelOutline,
    outline = PixelOutline,
    outlineVariant = Color(0xFF23252A),
    error = PixelRed,
    onError = PixelPureWhite,
    errorContainer = PixelRedSoft,
    onErrorContainer = Color(0xFFF2B8B5)
)

val CadreShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun CadreTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CadreDarkColorScheme,
        typography = CadreTypography,
        shapes = CadreShapes,
        content = content
    )
}
