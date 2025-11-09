package com.g58810.project_1.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = white,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    surface = barDark,
    onSurface = white,
    primaryContainer = buttonBackgroundDark,
    onPrimaryContainer = white,
    onBackground = backgroundCardDark
)

private val LightColorScheme = lightColorScheme(
    primary = black,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    surface = barLight,
    onSurface = black,
    primaryContainer = buttonBackgroundLight,
    onPrimaryContainer = white,
    onBackground = backgroundCardLight,

)

@Composable
fun ApplicationTheme(
    darkTheme: Boolean, content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme

    }
    MaterialTheme(
        colorScheme = colors, typography = Typography, content = content
    )


}