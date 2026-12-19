package id.kope.desktop.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import id.kope.desktop.launcher.DesktopState
import id.kope.desktop.launcher.ThemeMode
import id.kope.desktop.launcher.Wallpaper
import id.kope.desktop.launcher.Wallpapers
import kotlinx.coroutines.launch

@Composable
fun DesktopScreen(state: DesktopState) {
    val wallpaper = Wallpapers[state.wallpaperIndex % Wallpapers.size]
    var menuAt by remember { mutableStateOf<Offset?>(null) }
    val focusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()

    // Launcher tidak boleh "keluar" dengan tombol Back: Back hanya menutup panel.
    BackHandler {
        if (menuAt != null) menuAt = null else state.closeOverlays()
    }
    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    Box(
        Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { handleShortcut(it, state) }
            .focusRequester(focusRequester)
            .focusable()
    ) {
        WallpaperLayer(wallpaper)

        Column(Modifier.fillMaxSize()) {
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val menuMaxHeight = (maxHeight - 16.dp).coerceAtMost(540.dp)

                // Permukaan desktop: ketuk = tutup panel, tekan lama / klik kanan = menu desktop.
                Box(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    menuAt = null
                                    state.closeOverlays()
                                },
                                onLongPress = { menuAt = it },
                            )
                        }
                        .onSecondaryClick { menuAt = it }
                ) {
                    DesktopIcons(state)
                    DesktopContextMenu(
                        state = state,
                        at = menuAt,
                        onDismiss = { menuAt = null },
                        onRefresh = { scope.launch { state.refresh() } },
                    )
                }

                if (state.startOpen) {
                    StartMenu(
                        state = state,
                        maxMenuHeight = menuMaxHeight,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
                    )
                }
            }
            Taskbar(state)
        }

        if (state.drawerOpen) {
            AppDrawer(state)
        }
    }
}

@Composable
private fun WallpaperLayer(wallpaper: Wallpaper) {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.linearGradient(
                colors = wallpaper.colors,
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height),
            )
        )
        val r = size.minDimension * 0.7f
        val c1 = Offset(size.width * 0.78f, size.height * 0.22f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(wallpaper.glow.copy(alpha = 0.35f), Color.Transparent),
                center = c1,
                radius = r,
            ),
            radius = r,
            center = c1,
        )
        val c2 = Offset(size.width * 0.15f, size.height * 0.85f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(wallpaper.glow.copy(alpha = 0.18f), Color.Transparent),
                center = c2,
                radius = r,
            ),
            radius = r,
            center = c2,
        )
    }
}

@Composable
private fun DesktopIcons(state: DesktopState) {
    val pinned = state.pinned
    if (pinned.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Desktop masih kosong.\nBuka Menu Start lalu sematkan aplikasi.",
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
            )
        }
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(96.dp),
        contentPadding = PaddingValues(12.dp),
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
    ) {
        items(pinned, key = { it.key }) { app ->
            AppTile(app = app, state = state, labelColor = Color.White, labelShadow = true)
        }
    }
}

private fun ThemeMode.label(): String = when (this) {
    ThemeMode.SYSTEM -> "Ikuti sistem"
    ThemeMode.LIGHT -> "Terang"
    ThemeMode.DARK -> "Gelap"
}

@Composable
private fun DesktopContextMenu(
    state: DesktopState,
    at: Offset?,
    onDismiss: () -> Unit,
    onRefresh: () -> Unit,
) {
    val density = LocalDensity.current
    val offset = if (at != null) {
        with(density) { DpOffset(at.x.toDp(), at.y.toDp()) }
    } else {
        DpOffset.Zero
    }
    DropdownMenu(expanded = at != null, onDismissRequest = onDismiss, offset = offset) {
        DropdownMenuItem(
            text = { Text("Menu Start") },
            onClick = { onDismiss(); state.toggleStart() },
        )
        DropdownMenuItem(
            text = { Text("Semua aplikasi") },
            onClick = { onDismiss(); state.openDrawer() },
        )
        DropdownMenuItem(
            text = { Text("Ganti wallpaper (${Wallpapers[state.wallpaperIndex % Wallpapers.size].name})") },
            onClick = { onDismiss(); state.nextWallpaper() },
        )
        DropdownMenuItem(
            text = { Text("Tema: ${state.themeMode.label()}") },
            onClick = { onDismiss(); state.cycleTheme() },
        )
        DropdownMenuItem(
            text = { Text("Segarkan daftar aplikasi") },
            onClick = { onDismiss(); onRefresh() },
        )
        DropdownMenuItem(
            text = { Text("Pengaturan Android") },
            onClick = { onDismiss(); state.openSystemSettings() },
        )
        DropdownMenuItem(
            text = { Text("Pilih launcher default") },
            onClick = { onDismiss(); state.openHomeSettings() },
        )
    }
}

/**
 * Pintasan keyboard:
 *  - Meta (tombol Windows) ditekan sendiri : buka/tutup Menu Start
 *  - Ctrl + Esc                            : buka/tutup Menu Start
 *  - Meta + A                              : Semua aplikasi
 *  - Meta + D                              : tutup semua panel (tampilkan desktop)
 *  - Esc                                   : tutup panel yang terbuka
 */
private fun handleShortcut(e: KeyEvent, state: DesktopState): Boolean {
    val key = e.key
    if (key == Key.MetaLeft || key == Key.MetaRight) {
        if (e.type != KeyEventType.KeyUp) return false
        val used = state.metaComboUsed
        state.metaComboUsed = false
        if (!used) state.toggleStart()
        return true
    }
    if (e.type == KeyEventType.KeyDown && e.isMetaPressed) {
        state.metaComboUsed = true
        return when (key) {
            Key.A -> {
                state.openDrawer()
                true
            }
            Key.D -> {
                state.closeOverlays()
                true
            }
            else -> false
        }
    }
    if (e.type == KeyEventType.KeyUp && key == Key.Escape) {
        if (e.isCtrlPressed) {
            state.toggleStart()
            return true
        }
        if (state.startOpen || state.drawerOpen) {
            state.closeOverlays()
            return true
        }
    }
    return false
}
