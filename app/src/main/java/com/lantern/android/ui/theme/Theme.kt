package com.lantern.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LanternColorScheme = darkColorScheme(
    primary = White,
    onPrimary = Black,
    secondary = White,
    onSecondary = Black,
    background = Black,
    onBackground = White,
    surface = Black,
    onSurface = White,
    surfaceContainer = Black,
    onSurfaceVariant = Dim,
    outline = Dim,
)

@Composable
fun LanternTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LanternColorScheme,
        typography = Typography,
        content = content
    )
}
