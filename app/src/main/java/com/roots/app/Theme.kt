package com.roots.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RootsColors = lightColorScheme(
    primary = Color(0xFF0A2FA6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE4FF),
    onPrimaryContainer = Color(0xFF001345),
    secondary = Color(0xFF1B3A8C),
    onSecondary = Color.White,
    background = Color(0xFFF4F6FA),
    onBackground = Color(0xFF111111),
    surface = Color.White,
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFE8ECF5),
    onSurfaceVariant = Color(0xFF555555),
    error = Color(0xFFB3261E),
    onError = Color.White
)

@Composable
fun RootsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = RootsColors, content = content)
}