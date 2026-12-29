package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = Color.White,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = OnSaffronContainer,
    secondary = TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = TealContainer,
    onSecondaryContainer = OnTealContainer,
    tertiary = IndigoTertiary,
    onTertiary = Color.White,
    tertiaryContainer = IndigoContainer,
    onTertiaryContainer = OnIndigoContainer,
    background = SunlitBackground,
    onBackground = InkDark,
    surface = SunlitSurface,
    onSurface = InkDark,
    surfaceVariant = SunlitSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = WarmOutline,
    error = ErrorCoral,
    errorContainer = ErrorCoralBg
)

private val DarkColorScheme = darkColorScheme(
    primary = SaffronLight,
    onPrimary = Color(0xFF421C00),
    primaryContainer = DarkSaffronContainer,
    onPrimaryContainer = SaffronContainer,
    secondary = TealLight,
    onSecondary = Color(0xFF00322C),
    secondaryContainer = DarkTealContainer,
    onSecondaryContainer = TealContainer,
    tertiary = IndigoLight,
    onTertiary = Color(0xFF19125E),
    tertiaryContainer = DarkIndigoContainer,
    onTertiaryContainer = IndigoContainer,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline,
    error = AccentCoral,
    errorContainer = Color(0xFF4D1A1A)
)

val VachanaiShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun VachanaiTheme(
    darkTheme: Boolean = false, // Kids reading apps default to warm sunlit cream for clarity; supports dark if toggled
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = VachanaiShapes,
        content = content
    )
}
