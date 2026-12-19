package id.kope.desktop.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.kope.desktop.launcher.AppSearch
import id.kope.desktop.launcher.DesktopState

/** App drawer layar penuh: semua aplikasi terpasang, urut abjad, dengan pencarian. */
@Composable
fun AppDrawer(state: DesktopState, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    val results = remember(query, state.apps) { AppSearch.filter(state.apps, query) { it.label } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background.copy(alpha = 0.97f))
            .pointerInput(Unit) { detectTapGestures { } }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SearchField(
                query = query,
                onQueryChange = { query = it },
                onSubmit = { results.firstOrNull()?.let { state.openApp(it) } },
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = { state.closeOverlays() }) {
                Text("Tutup", color = scheme.primary)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Semua aplikasi (${results.size})",
            color = scheme.onSurfaceVariant,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(6.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(92.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(results, key = { it.key }) { app ->
                AppTile(app = app, state = state)
            }
        }
    }
}
