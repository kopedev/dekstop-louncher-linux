package id.kope.desktop.launcher

/** Logika daftar aplikasi tersemat (desktop/Start/taskbar). Murni Kotlin agar bisa diuji. */
object PinList {
    val PREFERRED_PACKAGES = listOf(
        "com.android.chrome",
        "com.android.settings",
        "com.google.android.apps.photos",
        "com.miui.gallery",
        "com.android.camera",
        "com.mi.android.globalFileexplorer",
        "com.google.android.dialer",
        "com.google.android.apps.messaging",
        "com.google.android.youtube",
        "com.android.vending",
    )

    fun encode(keys: List<String>): String = keys.joinToString("|")

    fun decode(raw: String?): List<String> =
        if (raw.isNullOrEmpty()) emptyList() else raw.split("|").filter { it.isNotBlank() }

    /** Pin awal saat pertama dijalankan: aplikasi umum yang terpasang, dilengkapi sampai [minimum]. */
    fun defaults(
        installed: List<String>,
        preferred: List<String> = PREFERRED_PACKAGES,
        max: Int = 8,
        minimum: Int = 6,
    ): List<String> {
        val picked = LinkedHashSet<String>()
        for (pkg in preferred) {
            val match = installed.firstOrNull { it.substringBefore('/') == pkg }
            if (match != null) picked.add(match)
        }
        for (key in installed) {
            if (picked.size >= minimum) break
            picked.add(key)
        }
        return picked.take(max)
    }
}
