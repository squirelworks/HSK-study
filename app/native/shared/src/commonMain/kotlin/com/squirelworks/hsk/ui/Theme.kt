package com.squirelworks.hsk.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Accent = Color(0xFF8C2F2F)
private val Paper = Color(0xFFF7F3EA)
private val Ink = Color(0xFF1C1917)

private val LightColors = lightColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    onSurfaceVariant = Color(0xFF3A342C),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE7B4B0),
    onPrimary = Color(0xFF3B1212),
    background = Color(0xFF1C1917),
    onBackground = Color(0xFFF7F3EA),
    surface = Color(0xFF1C1917),
    onSurface = Color(0xFFF7F3EA),
    onSurfaceVariant = Color(0xFFE6D9C8),
)

@Composable
fun HskTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
