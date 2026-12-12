package com.squirelworks.topik.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.squirelworks.topik.platform.rememberHangulFontFamily

private val Accent = Color(0xFF1B4F8A)
private val Paper = Color(0xFFF7F3EA)
private val Ink = Color(0xFF1C1917)

private val LightColors = lightColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    onSurfaceVariant = Color(0xFF3A342C),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB7D0F0),
    onPrimary = Color(0xFF0E2748),
    background = Color(0xFF1C1917),
    onBackground = Color(0xFFF7F3EA),
    surface = Color(0xFF292524),
    onSurface = Color(0xFFF7F3EA),
    onSurfaceVariant = Color(0xFFE6D9C8),
)

val LocalHangulFont = staticCompositionLocalOf<FontFamily> { FontFamily.Default }

@Composable
fun TopikTheme(content: @Composable () -> Unit) {
    val hangul = rememberHangulFontFamily()
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(colorScheme = colors) {
        CompositionLocalProvider(
            LocalHangulFont provides hangul,
            LocalContentColor provides colors.onBackground,
            content = content,
        )
    }
}
