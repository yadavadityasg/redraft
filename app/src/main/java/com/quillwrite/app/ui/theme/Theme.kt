package com.quillwrite.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.quillwrite.app.data.FontSizeOption
import com.quillwrite.app.data.ThemeMode

private val LightColors = lightColorScheme(
    primary = Copper,
    onPrimary = Color.White,
    primaryContainer = CopperSoft,
    onPrimaryContainer = InkNavy,
    secondary = InkNavy,
    background = Mist,
    surface = Paper,
    surfaceVariant = Color(0xFFE8E2D6),
    onBackground = Ink,
    onSurface = Ink,
    error = Danger
)

private val DarkColors = darkColorScheme(
    primary = DarkCopper,
    onPrimary = Color(0xFF3A1808),
    primaryContainer = Color(0xFF4A2A18),
    onPrimaryContainer = CopperSoft,
    secondary = DarkCopper,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = Color(0xFF222A3A),
    onBackground = DarkInk,
    onSurface = DarkInk,
    error = Color(0xFFFFB4AB)
)

@Composable
fun RedraftTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontSize: FontSizeOption = FontSizeOption.MEDIUM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = scaledTypography(fontSize.scale),
        content = content
    )
}
