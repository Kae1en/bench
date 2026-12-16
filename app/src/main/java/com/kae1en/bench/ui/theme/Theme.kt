package com.kae1en.bench.ui.theme

import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.kae1en.bench.R

/** Whether the app follows the phone's light or dark setting, or always uses one. */
enum class ThemeMode { SYSTEM, DARK, LIGHT }

/**
 * The color the app uses for buttons, switches and highlights. Each one has a bright form for the
 * dark theme and a deeper form for the light theme, so text and marks on it stay readable in both.
 */
enum class Accent(@StringRes val label: Int, val dark: Color, val light: Color) {
    BLUE(R.string.color_blue, Color(0xFF19C8FF), Color(0xFF0079C2)),
    INDIGO(R.string.color_indigo, Color(0xFF7C6CFF), Color(0xFF4A3FC9)),
    PURPLE(R.string.color_purple, Color(0xFFC26BFF), Color(0xFF8E3ABF)),
    PINK(R.string.color_pink, Color(0xFFFF3D8B), Color(0xFFC91363)),
    RED(R.string.color_red, Color(0xFFFF3B4E), Color(0xFFC9102B)),
    ORANGE(R.string.color_orange, Color(0xFFFF9A3D), Color(0xFFC05A00)),
    YELLOW(R.string.color_yellow, Color(0xFFFFD84A), Color(0xFF8A6A00)),
    GREEN(R.string.color_green, Color(0xFF3DF28A), Color(0xFF16873F)),
    CYAN(R.string.color_cyan, Color(0xFF2EE6E6), Color(0xFF007C82)),
    GRAPHITE(R.string.color_graphite, Color(0xFFA7B4CC), Color(0xFF5F6C82)),
}

/** Black on a light color and white on a dark one, whichever reads better. */
private fun contentOn(color: Color): Color = if (color.luminance() > 0.4f) Color.Black else Color.White

/**
 * The colors every screen draws with, beyond what Material has a slot for. Grouped lists sit on a
 * `background` and are made of `surface` cards; `raised` is for controls inside a card.
 */
data class Palette(
    val background: Color,
    val backgroundAlt: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val raised: Color,
    val separator: Color,
    val text: Color,
    val textDim: Color,
    val accent: Color,
    val accentAlt: Color,
    val onAccent: Color,
    val danger: Color,
    val success: Color,
    val warning: Color,
    val isDark: Boolean,
)

private fun paletteFor(accent: Accent, dark: Boolean): Palette = if (dark) {
    Palette(
        background = Color(0xFF060913),
        backgroundAlt = Color(0xFF100A26),
        surface = Color(0xFF0F172B),
        surfaceHigh = Color(0xFF15203A),
        raised = Color(0xFF1A2742),
        separator = Color(0xFF253556),
        text = Color(0xFFF2F7FF),
        textDim = Color(0xFF8DA2C6),
        accent = accent.dark,
        accentAlt = Color(0xFFFF3D8B),
        onAccent = contentOn(accent.dark),
        danger = Color(0xFFFF3B5C),
        success = Color(0xFF2BF59A),
        warning = Color(0xFFFFD84A),
        isDark = true,
    )
} else {
    Palette(
        background = Color(0xFFF2F5FC),
        backgroundAlt = Color(0xFFE8ECFA),
        surface = Color(0xFFFFFFFF),
        surfaceHigh = Color(0xFFF7FAFF),
        raised = Color(0xFFE6EBF7),
        separator = Color(0xFFCFD8EC),
        text = Color(0xFF070D1C),
        textDim = Color(0xFF586A8C),
        accent = accent.light,
        accentAlt = Color(0xFFD1146A),
        onAccent = contentOn(accent.light),
        danger = Color(0xFFD91E38),
        success = Color(0xFF12894A),
        warning = Color(0xFFB25000),
        isDark = false,
    )
}

/**
 * Spacing, in a Fibonacci sequence: each step is about 1.6 times the one before, the golden ratio.
 * Using only these keeps every gap on every screen in proportion with the others.
 */
object Space {
    val hairline: Dp = 1.dp
    val xs: Dp = 4.dp
    val s: Dp = 8.dp
    val m: Dp = 13.dp
    val l: Dp = 21.dp
    val xl: Dp = 34.dp
    val xxl: Dp = 55.dp
}

private val LocalPalette = staticCompositionLocalOf { paletteFor(Accent.BLUE, dark = true) }

/** The palette of the current theme. */
object AppTheme {
    val palette: Palette
        @Composable
        @ReadOnlyComposable
        get() = LocalPalette.current
}

private fun materialColors(p: Palette): ColorScheme {
    val base = if (p.isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = p.accent,
        onPrimary = p.onAccent,
        secondary = p.accentAlt,
        onSecondary = contentOn(p.accentAlt),
        background = p.background,
        onBackground = p.text,
        surface = p.surface,
        onSurface = p.text,
        surfaceVariant = p.raised,
        onSurfaceVariant = p.textDim,
        outline = p.separator,
        outlineVariant = p.separator,
        error = p.danger,
        onError = Color.White,
        surfaceContainer = p.surface,
        surfaceContainerHigh = p.surface,
        surfaceContainerHighest = p.raised,
    )
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Applies the app's look: neon esports colors from the chosen mode and accent, Chakra Petch titles, sharp corners. */
@Composable
fun BenchTheme(mode: ThemeMode, accent: Accent, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val palette = paletteFor(accent, dark)
    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(
            colorScheme = materialColors(palette),
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
