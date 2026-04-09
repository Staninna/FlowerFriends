package com.staninna.flowerfriends.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PetalYellow,
    secondary = LeafGreen,
    tertiary = PetalPink,
    background = Ink,
    surface = ColorTokens.DarkSurface,
    onPrimary = Ink,
    onSecondary = Cream,
    onTertiary = Ink,
    onBackground = Cream,
    onSurface = Cream
)

private val LightColorScheme = lightColorScheme(
    primary = Sage,
    secondary = LeafGreen,
    tertiary = PetalYellow,
    background = SkyBottom,
    surface = Cream,
    onPrimary = Cream,
    onSecondary = Cream,
    onTertiary = Ink,
    onBackground = Ink,
    onSurface = Ink
)

object ColorTokens {
    val DarkSurface = Color(0xFF3B3154)
}

@Composable
fun FlowerFriendsTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
