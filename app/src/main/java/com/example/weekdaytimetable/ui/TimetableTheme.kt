package com.example.weekdaytimetable.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF236B50),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EDDF),
    onPrimaryContainer = Color(0xFF123D2B),
    background = Color(0xFFF7FAF7),
    surface = Color(0xFFF7FAF7),
    surfaceVariant = Color(0xFFE4EBE5),
    onSurface = Color(0xFF18251D),
    onSurfaceVariant = Color(0xFF4D6355),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9AD6B4),
    onPrimary = Color(0xFF003824),
    primaryContainer = Color(0xFF164E36),
    onPrimaryContainer = Color(0xFFB6F2CF),
    background = Color(0xFF101512),
    surface = Color(0xFF101512),
    surfaceVariant = Color(0xFF26342B),
    onSurface = Color(0xFFE0E8E0),
    onSurfaceVariant = Color(0xFFB8CBBE),
)

@Composable
fun TimetableTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, content = content)
}
