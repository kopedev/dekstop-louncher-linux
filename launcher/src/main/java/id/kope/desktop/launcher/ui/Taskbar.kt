package id.kope.desktop.launcher.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.text.format.DateFormat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import id.kope.desktop.launcher.DesktopState
import kotlinx.coroutines.delay
import java.util.Date

@Composable
fun Taskbar(state: DesktopState, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val lineColor = scheme.outline

    Box(
        modifier
            .fillMaxWidth()
            .background(scheme.surface.copy(alpha = 0.92f))
            .drawBehind {
                drawLine(lineColor, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 1.dp.toPx())
            }
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(56.dp)
                .padding(horizontal = 8.dp)
        ) {
            val compact = maxWidth < 600.dp

            Row(
                Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TaskbarButton(onClick = { state.toggleStart() }, active = state.startOpen) {
                    Text("K", color = scheme.primary, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
                if (!compact) {
                    SearchPill(onClick = { state.toggleStart() })
                }
                state.pinned.take(if (compact) 3 else 6).forEach { app ->
                    TaskbarButton(onClick = { state.openApp(app) }) {
                        Image(bitmap = app.icon, contentDescription = app.label, modifier = Modifier.size(28.dp))
                    }
                }
            }

            Tray(Modifier.align(Alignment.CenterEnd), compact)
        }
    }
}

@Composable
private fun TaskbarButton(
    onClick: () -> Unit,
    active: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bg = when {
        active -> scheme.primary.copy(alpha = 0.22f)
        hovered -> scheme.onSurface.copy(alpha = 0.10f)
        else -> Color.Transparent
    }
    Box(
        Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun SearchPill(onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier
            .width(150.dp)
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(scheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text("Cari", color = scheme.onSurfaceVariant, fontSize = 13.sp)
    }
}

private data class BatteryInfo(val percent: Int, val charging: Boolean)

@Composable
private fun Tray(modifier: Modifier, compact: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val now = rememberNow()
    val battery = rememberBattery()
    val timeFormat = remember(context) { DateFormat.getTimeFormat(context) }
    val dateFormat = remember(context) { DateFormat.getMediumDateFormat(context) }

    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        battery?.let {
            Text(
                text = (if (it.charging) "⚡" else "") + "${it.percent}%",
                color = scheme.onSurface,
                fontSize = 12.sp,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = timeFormat.format(Date(now)),
                color = scheme.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
            if (!compact) {
                Text(text = dateFormat.format(Date(now)), color = scheme.onSurfaceVariant, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun rememberNow(): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            val t = System.currentTimeMillis()
            now = t
            delay(60_000L - (t % 60_000L) + 20L)
        }
    }
    return now
}

@Composable
private fun rememberBattery(): BatteryInfo? {
    val context = LocalContext.current
    var info by remember { mutableStateOf<BatteryInfo?>(null) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                if (intent != null) info = readBattery(intent)
            }
        }
        val sticky = ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        if (sticky != null) info = readBattery(sticky)
        onDispose { context.unregisterReceiver(receiver) }
    }
    return info
}

private fun readBattery(intent: Intent): BatteryInfo? {
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    if (level < 0 || scale <= 0) return null
    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    return BatteryInfo(level * 100 / scale, charging)
}
