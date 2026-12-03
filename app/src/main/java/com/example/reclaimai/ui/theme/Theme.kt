package com.example.reclaimai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = SaaSDeepNavy,
    onPrimary = Color.White,
    secondary = SaaSElectricBlue,
    onSecondary = Color.White,
    tertiary = SaaSCyanAccent,
    background = SaaSBackground,
    surface = SurfaceWhite,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = BorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = SaaSElectricBlue,
    onPrimary = Color.White,
    secondary = SaaSCyanAccent,
    onSecondary = SaaSDeepNavy,
    tertiary = SaaSCyanAccent,
    background = Color(0xFF090D16),
    surface = Color(0xFF111827),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    outline = Color(0xFF374151)
)

@Composable
fun ReclaimAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
