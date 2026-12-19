package id.kope.desktop.launcher

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Seluruh state desktop: daftar aplikasi, pin, tema, wallpaper, dan panel yang terbuka. */
class DesktopState(
    private val context: Context,
    private val prefs: LauncherPrefs,
    private val repo: AppRepository,
) {
    var apps by mutableStateOf<List<AppInfo>>(emptyList())
        private set
    var pinnedKeys by mutableStateOf(prefs.pinnedKeys)
        private set
    var themeMode by mutableStateOf(prefs.themeMode)
        private set
    var wallpaperIndex by mutableIntStateOf(prefs.wallpaperIndex)
        private set

    var startOpen by mutableStateOf(false)
    var drawerOpen by mutableStateOf(false)

    /** true bila tombol Meta dipakai sebagai kombinasi (Meta+A, Meta+D) sehingga tidak membuka Start. */
    var metaComboUsed = false

    val pinned: List<AppInfo>
        get() {
            val byKey = apps.associateBy { it.key }
            return pinnedKeys.mapNotNull { byKey[it] }
        }

    suspend fun refresh() {
        val loaded = withContext(Dispatchers.IO) { repo.loadApps() }
        apps = loaded
        if (loaded.isNotEmpty() && !prefs.hasPinnedPref) {
            updatePins(PinList.defaults(loaded.map { it.key }))
        }
    }

    fun isPinned(app: AppInfo): Boolean = app.key in pinnedKeys

    fun togglePin(app: AppInfo) {
        updatePins(if (isPinned(app)) pinnedKeys - app.key else pinnedKeys + app.key)
    }

    private fun updatePins(keys: List<String>) {
        pinnedKeys = keys
        prefs.pinnedKeys = keys
    }

    fun cycleTheme() {
        themeMode = when (themeMode) {
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.SYSTEM
        }
        prefs.themeMode = themeMode
    }

    fun nextWallpaper() {
        wallpaperIndex = (wallpaperIndex + 1) % Wallpapers.size
        prefs.wallpaperIndex = wallpaperIndex
    }

    fun closeOverlays() {
        startOpen = false
        drawerOpen = false
    }

    fun toggleStart() {
        drawerOpen = false
        startOpen = !startOpen
    }

    fun openDrawer() {
        startOpen = false
        drawerOpen = true
    }

    fun openApp(app: AppInfo) {
        closeOverlays()
        repo.launch(app)
    }

    fun openAppInfo(app: AppInfo) {
        closeOverlays()
        startSafely(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}"))
        )
    }

    fun openSystemSettings() {
        closeOverlays()
        startSafely(Intent(Settings.ACTION_SETTINGS))
    }

    /** Layar resmi Android untuk memilih aplikasi layar utama (launcher default). */
    fun openHomeSettings() {
        closeOverlays()
        startSafely(Intent(Settings.ACTION_HOME_SETTINGS))
    }

    private fun startSafely(intent: Intent) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            Toast.makeText(context, "Layar pengaturan tidak tersedia di perangkat ini", Toast.LENGTH_SHORT).show()
        }
    }
}
