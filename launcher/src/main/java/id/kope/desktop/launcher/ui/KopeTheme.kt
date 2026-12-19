package id.kope.desktop.launcher.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import id.kope.desktop.launcher.ThemeMode

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE0A458),
    onPrimary = Color(0xFF2A1C05),
    background = Color(0xFF14171C),
    onBackground = Color(0xFFEDE8E0),
    surface = Color(0xFF1C2027),
    onSurface = Color(0xFFEDE8E0),
    surfaceVariant = Color(0xFF272C35),
    onSurfaceVariant = Color(0xFFB8B2A7),
    outline = Color(0xFF3A404B),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF9A5B13),
    onPrimary = Color(0xFFFFFFFF),
    background = Color(0xFFF4F1EC),
    onBackground = Color(0xFF1B1A17),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1A17),
    surfaceVariant = Color(0xFFE9E4DB),
    onSurfaceVariant = Color(0xFF5B564C),
    outline = Color(0xFFCFC8BA),
)

@Composable
fun KopeTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val scheme = if (dark) DarkColors else LightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                // Wallpaper selalu gelap -> ikon status bar terang; taskbar mengikuti tema.
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = !dark
            }
        }
    }

    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalContentColor provides scheme.onBackground, content = content)
    }
}
