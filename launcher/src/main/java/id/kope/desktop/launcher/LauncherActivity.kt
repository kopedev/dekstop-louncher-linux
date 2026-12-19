package id.kope.desktop.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.core.util.Consumer
import androidx.lifecycle.lifecycleScope
import id.kope.desktop.launcher.ui.DesktopScreen
import id.kope.desktop.launcher.ui.KopeTheme
import kotlinx.coroutines.launch

class LauncherActivity : ComponentActivity() {

    private lateinit var state: DesktopState
    private var receiverRegistered = false

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            lifecycleScope.launch { state.refresh() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        state = DesktopState(this, LauncherPrefs(this), AppRepository(this))

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(this, packageReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        receiverRegistered = true

        // Tombol Home ditekan saat launcher sudah di depan -> tutup semua panel.
        addOnNewIntentListener(Consumer<Intent> { state.closeOverlays() })

        lifecycleScope.launch { state.refresh() }

        setContent {
            KopeTheme(state.themeMode) {
                DesktopScreen(state)
            }
        }
    }

    override fun onDestroy() {
        if (receiverRegistered) unregisterReceiver(packageReceiver)
        super.onDestroy()
    }
}
