package id.kope.desktop.launcher

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class Wallpaper(val name: String, val colors: List<Color>, val glow: Color)

val Wallpapers: List<Wallpaper> = listOf(
    Wallpaper(
        "Kopi Senja",
        listOf(Color(0xFF1D1410), Color(0xFF4B2E1E), Color(0xFF9A6236)),
        Color(0xFFE0A458),
    ),
    Wallpaper(
        "Malam Biru",
        listOf(Color(0xFF0B1426), Color(0xFF173A6B), Color(0xFF2D7DD2)),
        Color(0xFF6EC1FF),
    ),
    Wallpaper(
        "Hutan Pagi",
        listOf(Color(0xFF0E1F1A), Color(0xFF1F5A47), Color(0xFF4FA37A)),
        Color(0xFFBFF0C8),
    ),
    Wallpaper(
        "Ungu Fajar",
        listOf(Color(0xFF1A1033), Color(0xFF4A2A8A), Color(0xFFB5586B)),
        Color(0xFFFFB38A),
    ),
)
