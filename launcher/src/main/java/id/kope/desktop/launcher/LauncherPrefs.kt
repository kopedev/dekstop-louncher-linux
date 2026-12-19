package id.kope.desktop.launcher

import android.content.Context

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Penyimpanan pengaturan launcher (hanya di penyimpanan privat aplikasi). */
class LauncherPrefs(context: Context) {
    private val sp = context.getSharedPreferences("kope_launcher", Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() = runCatching { ThemeMode.valueOf(sp.getString("theme", null) ?: "SYSTEM") }
            .getOrDefault(ThemeMode.SYSTEM)
        set(value) = sp.edit().putString("theme", value.name).apply()

    var wallpaperIndex: Int
        get() = sp.getInt("wallpaper", 0)
        set(value) = sp.edit().putInt("wallpaper", value).apply()

    val hasPinnedPref: Boolean
        get() = sp.contains("pinned")

    var pinnedKeys: List<String>
        get() = PinList.decode(sp.getString("pinned", null))
        set(value) = sp.edit().putString("pinned", PinList.encode(value)).apply()
}
