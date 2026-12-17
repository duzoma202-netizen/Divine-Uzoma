package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VioletDarkColorScheme = darkColorScheme(
    primary = VioletGlow,
    onPrimary = OnLightButton,
    primaryContainer = VioletPrimary,
    onPrimaryContainer = TextPrimary,
    secondary = MagentaPulse,
    onSecondary = TextPrimary,
    secondaryContainer = HeroStart,
    onSecondaryContainer = LavenderSoft,
    tertiary = LavenderBright,
    onTertiary = OnHeroButton,
    background = CosmicMidnight,
    onBackground = TextPrimary,
    surface = SidebarNavy,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedPlum,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = Color(0x18FFFFFF),
    error = ErrorRose,
    onError = Color.White
)

private val VioletShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun VioletMusicTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VioletDarkColorScheme,
        typography = VioletTypography,
        shapes = VioletShapes,
        content = content
    )
}
