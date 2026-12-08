package com.thienanz.drinkordare.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TactilePartyColorScheme = lightColorScheme(
    primary = BrandPurple,
    secondary = DeckCoral,
    tertiary = DeckGreen,
    background = BackgroundCream,
    surface = SurfaceWhite,
    surfaceVariant = BackgroundCream,
    onPrimary = SurfaceWhite,
    onSecondary = SurfaceWhite,
    onTertiary = SurfaceWhite,
    onBackground = InkBlack,
    onSurface = InkBlack,
    onSurfaceVariant = TextMuted
)

@Composable
fun DrinkOrDareTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TactilePartyColorScheme,
        typography = Typography,
        content = content
    )
}
