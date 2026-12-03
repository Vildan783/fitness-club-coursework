package com.fitstudio.mobile

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Lime = Color(0xFFD6FF3E)
val Ink = Color(0xFF111111)
val ClubBg = Color(0xFF090909)
val ClubSurface = Color(0xFF171717)
val ClubText = Color(0xFFF4F4F4)
val ClubMuted = Color(0xFF8E8E8E)

private val Colors = darkColorScheme(
    primary = Lime,
    onPrimary = Ink,
    secondary = Lime,
    onSecondary = Ink,
    background = ClubBg,
    onBackground = ClubText,
    surface = ClubSurface,
    onSurface = ClubText,
    surfaceVariant = Color(0xFF242424),
    onSurfaceVariant = ClubMuted
)

@Composable
fun FitStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
