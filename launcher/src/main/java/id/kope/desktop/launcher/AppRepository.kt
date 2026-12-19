package id.kope.desktop.launcher

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import android.widget.Toast
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

/** Membaca dan membuka aplikasi lewat PackageManager (API resmi, tanpa root). */
class AppRepository(private val context: Context) {

    @Suppress("DEPRECATION")
    fun loadApps(): List<AppInfo> {
        val pm = context.packageManager
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved: List<ResolveInfo> = if (Build.VERSION.SDK_INT >= 33) {
            pm.queryIntentActivities(query, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            pm.queryIntentActivities(query, 0)
        }
        return resolved
            .filter { it.activityInfo.packageName != context.packageName }
            .mapNotNull { info ->
                runCatching {
                    val ai = info.activityInfo
                    AppInfo(
                        key = "${ai.packageName}/${ai.name}",
                        packageName = ai.packageName,
                        className = ai.name,
                        label = info.loadLabel(pm).toString(),
                        icon = info.loadIcon(pm).toBitmap(ICON_PX, ICON_PX).asImageBitmap(),
                    )
                }.getOrNull()
            }
            .sortedBy { it.label.lowercase() }
    }

    fun launch(app: AppInfo) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.className)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            toastFail(app)
        } catch (e: SecurityException) {
            toastFail(app)
        }
    }

    private fun toastFail(app: AppInfo) {
        Toast.makeText(context, "Tidak dapat membuka ${app.label}", Toast.LENGTH_SHORT).show()
    }

    private companion object {
        const val ICON_PX = 96
    }
}
