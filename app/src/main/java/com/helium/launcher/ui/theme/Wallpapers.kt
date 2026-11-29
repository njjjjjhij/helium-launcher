package com.helium.launcher.ui.theme

import androidx.compose.ui.graphics.Color

data class WallpaperPreset(
    val id: String,
    val name: String,
    val colors: List<Color>,
)

val WallpaperPresets = listOf(
    WallpaperPreset("aurora", "Aurora", listOf(Color(0xFF050B18), Color(0xFF0B2A4A), Color(0xFF1F6F7A))),
    WallpaperPreset("daylight", "Daylight", listOf(Color(0xFFF7F8FC), Color(0xFFE5EBF7), Color(0xFFD9E2F3))),
    WallpaperPreset("midnight", "Midnight", listOf(Color(0xFF05060F), Color(0xFF101A38), Color(0xFF23306B))),
    WallpaperPreset("sunset", "Sunset", listOf(Color(0xFF1B0426), Color(0xFF5C1150), Color(0xFFD2553F))),
    WallpaperPreset("ember", "Ember", listOf(Color(0xFF120606), Color(0xFF3A0F0F), Color(0xFF8A2B12))),
    WallpaperPreset("moss", "Moss", listOf(Color(0xFF04120C), Color(0xFF0B2C1E), Color(0xFF1F5F44))),
    WallpaperPreset("ice", "Ice", listOf(Color(0xFF061018), Color(0xFF123048), Color(0xFF3E7C9E))),
    WallpaperPreset("blossom", "Blossom", listOf(Color(0xFF1A0713), Color(0xFF4A1030), Color(0xFFB0446E))),
    WallpaperPreset("graphite", "Graphite", listOf(Color(0xFF0A0A0B), Color(0xFF1A1A1D), Color(0xFF2C2C31))),
)
