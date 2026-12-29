package com.app.thenook.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Same palette as personal-store ("After-Hours Desk").
private val Night = Color(0xFF171216)
private val Night2 = Color(0xFF1C161B)
private val Line = Color(0xFF322731)
private val LineStrong = Color(0xFF483943)
private val Bone = Color(0xFFF5EEE4)
private val TextSoft = Color(0xFFC6B8BF)
private val Muted = Color(0xFFA3949D)
private val Amber = Color(0xFFF2B35C)
private val AmberInk = Color(0xFF2B1A06)

val NookMuted = Muted

private val NookColors = darkColorScheme(
    primary = Amber,
    onPrimary = AmberInk,
    primaryContainer = Color(0xFF4A3315),
    onPrimaryContainer = Color(0xFFFFE2BF),
    secondary = Amber,
    onSecondary = AmberInk,
    background = Night,
    onBackground = Bone,
    surface = Night,
    onSurface = Bone,
    surfaceVariant = Night2,
    onSurfaceVariant = TextSoft,
    surfaceContainer = Night2,
    surfaceContainerHigh = Line,
    surfaceContainerHighest = LineStrong,
    outline = LineStrong,
    outlineVariant = Line,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

@Composable
fun NookTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NookColors, content = content)
}
