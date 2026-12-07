package com.freeflix.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF0B0B0F)
val InkRaised = Color(0xFF16161D)
val InkCard = Color(0xFF24242E)
val Gold = Color(0xFFE4B15A)
val Cream = Color(0xFFF6F3EC)
val Mist = Color(0xFFB7B3C2)

private val Colors = darkColorScheme(
    primary = Gold,
    onPrimary = Color(0xFF1A1408),
    primaryContainer = Color(0xFF3A2E16),
    onPrimaryContainer = Cream,
    secondary = Gold,
    onSecondary = Color(0xFF1A1408),
    background = Ink,
    onBackground = Cream,
    surface = InkRaised,
    onSurface = Cream,
    surfaceVariant = InkCard,
    onSurfaceVariant = Mist,
    outline = Color(0xFF3A3A46),
)

@Composable
fun FreeFlixTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colors,
        content = content,
    )
}
