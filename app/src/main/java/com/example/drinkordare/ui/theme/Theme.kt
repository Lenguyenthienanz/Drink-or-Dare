package com.example.drinkordare.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkNeonColorScheme = darkColorScheme(
    primary = NeonPurple,
    secondary = NeonPink,
    tertiary = NeonCyan,
    background = BackgroundBlack,
    surface = SurfaceWhite,
    onPrimary = TextPrimary,
    onSecondary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun DrinkOrDareTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkNeonColorScheme,
        typography = Typography,
        content = content
    )
}