package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BrandEmerald,
    onPrimary = Color.White,
    primaryContainer = BrandMintSoft,
    onPrimaryContainer = BrandEmeraldDark,
    secondary = AccentAmber,
    onSecondary = Color.White,
    secondaryContainer = AccentAmberSoft,
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = AccentBlue,
    onTertiary = Color.White,
    tertiaryContainer = AccentBlueSoft,
    onTertiaryContainer = Color(0xFF1E3A8A),
    error = AccentRed,
    onError = Color.White,
    errorContainer = AccentRedSoft,
    onErrorContainer = Color(0xFF7F1D1D),
    background = SurfaceCanvas,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = TextSecondary,
    outline = BorderHairline,
    outlineVariant = Color(0xFFEAF0EE)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WaliKelasTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
