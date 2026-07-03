package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CalmDarkColorScheme = darkColorScheme(
    primary = CalmTeal,
    secondary = CalmBlue,
    tertiary = WarmAmber,
    background = DarkMidnight,
    surface = DarkSurface,
    onPrimary = DarkMidnight,
    onSecondary = TextLight,
    onTertiary = DarkMidnight,
    onBackground = TextLight,
    onSurface = TextLight
)

@Composable
fun BreathingTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CalmDarkColorScheme,
        typography = Typography,
        content = content
    )
}
