package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CUSTOM_BUILDER_TYPE_ID
import com.example.model.DotDensity
import com.example.model.LiveSnapshot
import com.example.model.WidgetCatalog
import com.example.model.WidgetConfig
import com.example.model.WidgetGridSize
import com.example.model.WidgetInteractiveAction
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalDotGridColors
import com.example.ui.widgets.DotGridBackdropCanvas
import com.example.ui.widgets.DotGridWidgetCard
import java.util.Locale

@Composable
fun MyWidgetsScreen(
    savedWidgets: List<WidgetConfig>,
    snapshot: LiveSnapshot,
    onCreateCustomWidget: () -> Unit,
    onInteract: (WidgetConfig) -> Unit,
    onEdit: (WidgetConfig) -> Unit,
    onPin: (WidgetConfig) -> Unit,
    onUnpin: (WidgetConfig) -> Unit,
    onDuplicate: (WidgetConfig) -> Unit,
    onDelete: (WidgetConfig) -> Unit,
    onClearAll: () -> Unit,
    onBrowseCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalDotGridColors.current

    val pendingDelete = remember { mutableStateOf<WidgetConfig?>(null) }
    val clearAll = remember { mutableStateOf(false) }
    val target = pendingDelete.value
    if (clearAll.value || target != null) {
        val dismiss = {
            pendingDelete.value = null
            clearAll.value = false
        }
        AlertDialog(
            onDismissRequest = dismiss,
            title = { Text(if (target == null) "Delete all saved widgets?" else "Delete this widget?") },
            text = {
                val name = target?.customName ?: "All saved designs"
                Text("$name will be deleted. This cannot be undone.")
            },
            dismissButton = { TextButton(onClick = dismiss) { Text("Cancel") } },
            confirmButton = {
                TextButton(onClick = {
                    if (target == null) onClearAll() else onDelete(target)
                    dismiss()
                }) { Text(if (target == null) "Delete all" else "Delete", color = ext.redAccent) }
            }
        )
    }

    val filter = rememberSaveable { mutableStateOf(0) }
    val visible = savedWidgets.filter {
        when (filter.value) {
            1 -> it.appWidgetId > 0
            2 -> it.appWidgetId <= 0
            else -> true
        }
    }
    LazyColumn(modifier.fillMaxSize().background(ext.canvas),
        contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            MatrixHeading("My widgets")
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onBrowseCatalog, modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ext.ink, contentColor = ext.canvas)) {
                    Text("Browse widgets")
                }
                Button(onClick = onCreateCustomWidget, modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SignalRed, contentColor = androidx.compose.ui.graphics.Color.White)) {
                    Text("+ Create")
                }
            }
        }
        if (savedWidgets.isEmpty()) {
            item {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(ext.cardSurface)
                    .cosmicDotBackdrop(ext.dotMatrix, ext.isLightMode).padding(26.dp)) {
                    Text("Save your first design", color = ext.ink, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(12.dp))
                    Text("Browse widgets, choose a design and tap Save. You can edit it here before adding it to your home screen.",
                        color = ext.mutedInk, style = MaterialTheme.typography.bodyLarge)
                }
            }
        } else {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All (${savedWidgets.size})", "On home", "Saved only").forEachIndexed { i, label ->
                        item { Choice(label, filter.value == i) { filter.value = i } }
                    }
                }
            }
            if (visible.isEmpty()) item {
                Text(if (filter.value == 1) "No pinned widgets yet." else "All your widgets are on your home screen.", color = ext.mutedInk)
            }
            items(visible, key = { it.id }) { config ->
                val menu = remember { mutableStateOf(false) }
                val pinned = config.appWidgetId > 0
                Column(Modifier.animateItem().fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(ext.cardSurface)
                    .padding(12.dp).testTag("saved_widget_${config.id}")) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(92.dp)) {
                            DotGridWidgetCard(config, snapshot, Modifier.fillMaxWidth(), onClick = { onEdit(config) })
                        }
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(config.customName, color = ext.ink, style = MaterialTheme.typography.titleMedium)
                            Text(config.gridSize.label + if (pinned) " · On home" else " · Saved",
                                color = ext.mutedInk, style = MaterialTheme.typography.bodySmall)
                        }
                        Box {
                            IconButton(onClick = { menu.value = true }) {
                                Icon(Icons.Default.MoreVert, "More options for ${config.customName}", tint = ext.ink)
                            }
                            DropdownMenu(expanded = menu.value, onDismissRequest = { menu.value = false }) {
                                if (WidgetCatalog.resolveInteractiveAction(config) != WidgetInteractiveAction.NONE) {
                                    DropdownMenuItem(text = { Text("Test action") }, onClick = { menu.value = false; onInteract(config) })
                                }
                                DropdownMenuItem(text = { Text("Duplicate") }, onClick = { menu.value = false; onDuplicate(config) })
                                if (pinned) DropdownMenuItem(text = { Text("Unpin") }, onClick = { menu.value = false; onUnpin(config) })
                                DropdownMenuItem(text = { Text("Delete") }, onClick = { menu.value = false; pendingDelete.value = config })
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onEdit(config) }, modifier = Modifier.weight(1f)) { Text("Edit", color = ext.ink) }
                        Button(onClick = { onPin(config) }, modifier = Modifier.weight(1.5f),
                            colors = ButtonDefaults.buttonColors(containerColor = ext.ink, contentColor = ext.canvas)) {
                            Text(if (pinned) "Pin again" else "Pin to home")
                        }
                    }
                }
            }
            if (filter.value == 0) item {
                TextButton(onClick = { clearAll.value = true }) { Text("Delete all saved widgets", color = ext.mutedInk) }
            }
        }
    }
}
