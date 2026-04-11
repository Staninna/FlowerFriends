package com.staninna.flowerfriends.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Bubblegum,
    secondary = MintLeaf,
    tertiary = LemonPop,
    background = SkyBottom,
    surface = Cream,
    surfaceVariant = Cloud,
    onPrimary = Ink,
    onSecondary = Ink,
    onTertiary = Ink,
    onBackground = Ink,
    onSurface = Ink,
)

private val DarkColorScheme = darkColorScheme(
    primary = Bubblegum,
    secondary = MintLeaf,
    tertiary = LemonPop,
    background = Color(0xFF1A1126),
    surface = Color(0xFF2A1E3A),
    surfaceVariant = Color(0xFF37264B),
    onPrimary = Ink,
    onSecondary = Ink,
    onTertiary = Ink,
    onBackground = Cream,
    onSurface = Cream,
)

@Immutable
data class BlossomSpacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 20.dp,
    val xxl: Dp = 28.dp,
)

@Immutable
data class BlossomRadii(
    val chip: Dp = 16.dp,
    val field: Dp = 20.dp,
    val card: Dp = 24.dp,
    val dialog: Dp = 28.dp,
    val bubble: Dp = 999.dp,
)

@Immutable
data class BlossomBorders(
    val thin: Dp = 1.5.dp,
    val thick: Dp = 2.dp,
)

@Immutable
data class BlossomElevation(
    val low: Dp = 4.dp,
    val medium: Dp = 8.dp,
    val high: Dp = 12.dp,
)

@Immutable
data class BlossomMotion(
    val stickerOffset: Dp = 3.dp,
)

@Immutable
data class BlossomTokens(
    val spacing: BlossomSpacing = BlossomSpacing(),
    val radii: BlossomRadii = BlossomRadii(),
    val borders: BlossomBorders = BlossomBorders(),
    val elevation: BlossomElevation = BlossomElevation(),
    val motion: BlossomMotion = BlossomMotion(),
)

private val LocalBlossomTokens = staticCompositionLocalOf { BlossomTokens() }

object BlossomTheme {
    val tokens: BlossomTokens
        @Composable get() = LocalBlossomTokens.current
}

@Composable
fun FlowerFriendsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    androidx.compose.runtime.CompositionLocalProvider(
        LocalBlossomTokens provides BlossomTokens(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
