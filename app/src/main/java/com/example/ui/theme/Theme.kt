package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = ElectricCoral,
    onPrimary = Color.White,
    primaryContainer = ElectricCoralContainer,
    onPrimaryContainer = Color(0xFFFFD9E1),
    secondary = CyberCyan,
    onSecondary = Color(0xFF002026),
    secondaryContainer = CyberCyanContainer,
    onSecondaryContainer = Color(0xFFB3F8FF),
    tertiary = CreatorGold,
    onTertiary = Color(0xFF281B00),
    tertiaryContainer = CreatorGoldContainer,
    onTertiaryContainer = Color(0xFFFFE4A3),
    background = MidnightBg,
    onBackground = SlateTextPrimary,
    surface = MidnightSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = MidnightSurfaceHigh,
    onSurfaceVariant = SlateTextSecondary,
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF3A0000)
)

private val LightColorScheme = lightColorScheme(
    primary = DeepCoral,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4E8),
    onPrimaryContainer = Color(0xFF4C0519),
    secondary = DeepCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF082F49),
    tertiary = DeepGold,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF451A03),
    background = LightBg,
    onBackground = Color(0xFF0F172A),
    surface = LightSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = Color(0xFF475569)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
