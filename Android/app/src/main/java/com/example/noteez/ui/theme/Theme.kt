package com.example.noteez.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Poziom oświetlenia otoczenia. Później będzie go ustawiał czujnik. */
enum class LightMode { DIM, NORMAL, BRIGHT }

private fun scheme(
    primary: Color,
    secondary: Color,
    tertiary: Color,
    surface: Color,
    surfaceAlt: Color,
    text: Color,
    textMuted: Color,
    border: Color
) = darkColorScheme(
    primary = primary,
    onPrimary = Black,
    secondary = secondary,
    onSecondary = Black,
    tertiary = tertiary,
    onTertiary = Black,
    background = Black,
    onBackground = text,
    surface = surface,
    onSurface = text,
    surfaceVariant = surfaceAlt,
    onSurfaceVariant = textMuted,
    surfaceContainer = surface,
    surfaceContainerHigh = surfaceAlt,
    surfaceContainerHighest = surfaceAlt,
    outline = border,
    outlineVariant = border,
    error = Danger,
    onError = Black
)

private val DimColors = scheme(
    DimPrimary, DimSecondary, DimTertiary,
    NormalSurface, NormalSurfaceAlt, DimText, DimTextMuted, NormalBorder
)
private val NormalColors = scheme(
    PearlAqua, MutedTeal, Celadon,
    NormalSurface, NormalSurfaceAlt, NormalText, NormalTextMuted, NormalBorder
)
private val BrightColors = scheme(
    BrightPrimary, BrightSecondary, BrightTertiary,
    Black, Black, BrightText, BrightTextMuted, BrightBorder
)

@Composable
fun NoteEzTheme(
    mode: LightMode = LightMode.NORMAL,
    content: @Composable () -> Unit
) {
    val colors = when (mode) {
        LightMode.DIM -> DimColors
        LightMode.NORMAL -> NormalColors
        LightMode.BRIGHT -> BrightColors
    }
    MaterialTheme(colorScheme = colors, typography = Typography, content = content)
}