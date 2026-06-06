package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = DarkForestGreen,
    secondary = SoftMoss,
    tertiary = GoldSprout,
    background = SlateDarkBackground,
    surface = SurfaceDarkSlate,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color(0xFFE2EBE5),
    onSurface = Color(0xFFE2EBE5)
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    secondary = SageGreen,
    tertiary = SandAmber,
    background = WarmBeige,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = SlateLoam,
    onSurface = SlateLoam
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Turned off to enforce GREENROOTS' high-end bespoke branding design system
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
