package id.kope.desktop.launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.kope.desktop.launcher.AppInfo
import id.kope.desktop.launcher.DesktopState

/** Klik kanan mouse (tombol sekunder). Event dikonsumsi agar tidak diteruskan ke desktop di bawahnya. */
fun Modifier.onSecondaryClick(onClick: (Offset) -> Unit): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull()
            if (
                change != null &&
                event.type == PointerEventType.Press &&
                event.buttons.isSecondaryPressed &&
                !change.isConsumed
            ) {
                change.consume()
                onClick(change.position)
            }
        }
    }
}

@Composable
fun AppMenuItems(state: DesktopState, app: AppInfo, dismiss: () -> Unit) {
    DropdownMenuItem(
        text = { Text("Buka") },
        onClick = { dismiss(); state.openApp(app) },
    )
    DropdownMenuItem(
        text = { Text(if (state.isPinned(app)) "Lepas dari desktop" else "Sematkan ke desktop") },
        onClick = { dismiss(); state.togglePin(app) },
    )
    DropdownMenuItem(
        text = { Text("Info aplikasi") },
        onClick = { dismiss(); state.openAppInfo(app) },
    )
}

/** Ikon aplikasi + nama. Klik/ketuk = buka; klik kanan atau tekan lama = menu konteks; hover untuk mouse. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppTile(
    app: AppInfo,
    state: DesktopState,
    modifier: Modifier = Modifier,
    labelColor: Color = MaterialTheme.colorScheme.onSurface,
    iconSize: Dp = 52.dp,
    labelShadow: Boolean = false,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val hoverBg = if (hovered) labelColor.copy(alpha = 0.14f) else Color.Transparent

    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .width(iconSize + 32.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(hoverBg)
                .hoverable(interaction)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = { state.openApp(app) },
                    onLongClick = { menuOpen = true },
                )
                .onSecondaryClick { menuOpen = true }
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier.size(iconSize),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = app.label,
                color = labelColor,
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Center,
                    shadow = if (labelShadow) Shadow(color = Color.Black.copy(alpha = 0.7f), blurRadius = 6f) else null,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            AppMenuItems(state, app) { menuOpen = false }
        }
    }
}

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val focusModifier = if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = TextStyle(color = scheme.onSurface, fontSize = 15.sp),
        cursorBrush = SolidColor(scheme.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
        modifier = modifier.then(focusModifier),
        decorationBox = { inner ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(scheme.surfaceVariant)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text("Cari aplikasi…", color = scheme.onSurfaceVariant, fontSize = 15.sp)
                    }
                    inner()
                }
                if (query.isNotEmpty()) {
                    Text(
                        text = "×",
                        color = scheme.onSurfaceVariant,
                        fontSize = 22.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onQueryChange("") }
                            .padding(horizontal = 8.dp),
                    )
                }
            }
        },
    )
}
