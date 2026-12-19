package id.kope.desktop.launcher

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

/** Satu aplikasi Android yang bisa dibuka dari launcher. */
@Immutable
data class AppInfo(
    /** "paket/kelas" — unik per activity launcher. */
    val key: String,
    val packageName: String,
    val className: String,
    val label: String,
    val icon: ImageBitmap,
)
