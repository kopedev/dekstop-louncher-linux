package id.kope.desktop.launcher.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.kope.desktop.launcher.AppSearch
import id.kope.desktop.launcher.DesktopState

@Composable
fun StartMenu(state: DesktopState, maxMenuHeight: Dp, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val hasKeyboard = LocalConfiguration.current.keyboard != Configuration.KEYBOARD_NOKEYS

    // Dengan keyboard fisik: langsung bisa mengetik untuk mencari, seperti PC.
    LaunchedEffect(Unit) {
        if (hasKeyboard) runCatching { focusRequester.requestFocus() }
    }

    val results = remember(query, state.apps) { AppSearch.filter(state.apps, query) { it.label } }
    val searching = query.isNotBlank()
    val shown = if (searching) results else state.pinned

    Column(
        modifier = modifier
            .widthIn(max = 440.dp)
            .fillMaxWidth()
            .heightIn(max = maxMenuHeight)
            .shadow(16.dp, shape)
            .clip(shape)
            .background(scheme.surface.copy(alpha = 0.97f))
            .border(1.dp, scheme.outline, shape)
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(16.dp)
    ) {
        SearchField(
            query = query,
            onQueryChange = { query = it },
            onSubmit = { results.firstOrNull()?.let { state.openApp(it) } },
            focusRequester = focusRequester,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (searching) "Hasil pencarian" else "Disematkan",
            color = scheme.onSurfaceVariant,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(6.dp))

        if (shown.isEmpty()) {
            Text(
                text = if (searching) {
                    "Tidak ada aplikasi yang cocok."
                } else {
                    "Belum ada aplikasi tersemat. Buka Semua aplikasi, lalu tekan lama atau klik kanan sebuah aplikasi untuk menyematkannya."
                },
                color = scheme.onSurfaceVariant,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 12.dp),
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(80.dp),
                modifier = Modifier.weight(1f, fill = false),
            ) {
                items(shown, key = { it.key }) { app ->
                    AppTile(app = app, state = state, iconSize = 44.dp)
                }
            }
        }

        if (!searching) {
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = { state.openDrawer() }) {
                Text("Semua aplikasi  ›", color = scheme.primary)
            }
        }
    }
}
