package com.helium.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class HeliumStyle(val id: String, val title: String, val tagline: String) {
    PORCELAIN("porcelain", "Porcelain", "Bright, airy and exact"),
    GLASS("glass", "Liquid Glass", "Frosted panels, soft light"),
    MINIMAL("minimal", "Minimal", "Quiet surfaces, sharp type"),
    NEON("neon", "Neon", "Vivid glow, high contrast"),
    MONO("mono", "Mono", "Editorial black and white");

    companion object {
        fun fromId(id: String?): HeliumStyle = entries.firstOrNull { it.id == id } ?: GLASS
    }
}

data class HeliumPalette(
    val style: HeliumStyle,
    val background: List<Color>,
    val accent: Color,
    val onAccent: Color,
    val text: Color,
    val textDim: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val border: Color,
    val glowA: Color,
    val glowB: Color,
    val corner: Int,
    val light: Boolean,
    val glass: Boolean,
    val serif: Boolean = false,
)

private val Porcelain = HeliumPalette(
    style = HeliumStyle.PORCELAIN,
    background = listOf(Color(0xFFF7F8FC), Color(0xFFE5EBF7), Color(0xFFD9E2F3)),
    accent = Color(0xFF2563EB),
    onAccent = Color.White,
    text = Color(0xFF0B1220),
    textDim = Color(0xFF5C6675),
    surface = Color(0xB3FFFFFF),
    surfaceHigh = Color(0xF2FFFFFF),
    border = Color(0x1F0B1220),
    glowA = Color(0x332563EB),
    glowB = Color(0x26FF7AC8),
    corner = 28,
    light = true,
    glass = true,
)

private val LiquidGlass = HeliumPalette(
    style = HeliumStyle.GLASS,
    background = listOf(Color(0xFF070B16), Color(0xFF0C1830), Color(0xFF102A46)),
    accent = Color(0xFF7EE0FF),
    onAccent = Color(0xFF04121F),
    text = Color(0xFFF2F7FF),
    textDim = Color(0xFF9DB0C8),
    surface = Color(0x14FFFFFF),
    surfaceHigh = Color(0x22FFFFFF),
    border = Color(0x33FFFFFF),
    glowA = Color(0x557EE0FF),
    glowB = Color(0x448B5CF6),
    corner = 30,
    light = false,
    glass = true,
)

private val Minimal = HeliumPalette(
    style = HeliumStyle.MINIMAL,
    background = listOf(Color(0xFF0B0B0D), Color(0xFF121215), Color(0xFF17171B)),
    accent = Color(0xFFFFFFFF),
    onAccent = Color(0xFF0B0B0D),
    text = Color(0xFFF5F5F7),
    textDim = Color(0xFF8E8E93),
    surface = Color(0x14FFFFFF),
    surfaceHigh = Color(0x1FFFFFFF),
    border = Color(0x22FFFFFF),
    glowA = Color(0x0FFFFFFF),
    glowB = Color(0x08FFFFFF),
    corner = 24,
    light = false,
    glass = false,
)

private val Neon = HeliumPalette(
    style = HeliumStyle.NEON,
    background = listOf(Color(0xFF0A0014), Color(0xFF18002E), Color(0xFF2B0046)),
    accent = Color(0xFFFF4FD8),
    onAccent = Color(0xFF15001F),
    text = Color(0xFFFFF2FD),
    textDim = Color(0xFFC29BD6),
    surface = Color(0x1AFFFFFF),
    surfaceHigh = Color(0x26FFFFFF),
    border = Color(0x4DFF4FD8),
    glowA = Color(0x66FF4FD8),
    glowB = Color(0x5538BDF8),
    corner = 22,
    light = false,
    glass = false,
)

private val Mono = HeliumPalette(
    style = HeliumStyle.MONO,
    background = listOf(Color(0xFF080808), Color(0xFF111111), Color(0xFF191919)),
    accent = Color(0xFFFFFFFF),
    onAccent = Color(0xFF000000),
    text = Color(0xFFFAFAFA),
    textDim = Color(0xFF9A9A9A),
    surface = Color(0x0DFFFFFF),
    surfaceHigh = Color(0x1AFFFFFF),
    border = Color(0x33FFFFFF),
    glowA = Color(0x10FFFFFF),
    glowB = Color(0x08FFFFFF),
    corner = 10,
    light = false,
    glass = false,
    serif = true,
)

val HeliumPalettes = listOf(Porcelain, LiquidGlass, Minimal, Neon, Mono)

fun paletteFor(id: String?): HeliumPalette =
    HeliumPalettes.firstOrNull { it.style.id == id } ?: LiquidGlass

val LocalHeliumPalette = staticCompositionLocalOf { LiquidGlass }

object Helium {
    val palette: HeliumPalette
        @Composable get() = LocalHeliumPalette.current
}

@Composable
fun HeliumTheme(palette: HeliumPalette, content: @Composable () -> Unit) {
    val scheme = if (palette.light) {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            background = palette.background.first(),
            onBackground = palette.text,
            surface = palette.background[1],
            onSurface = palette.text,
        )
    } else {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            background = palette.background.first(),
            onBackground = palette.text,
            surface = palette.background[1],
            onSurface = palette.text,
        )
    }
    CompositionLocalProvider(LocalHeliumPalette provides palette) {
        MaterialTheme(colorScheme = scheme, typography = Typography(), content = content)
    }
}
