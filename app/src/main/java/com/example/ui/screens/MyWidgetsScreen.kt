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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ext.canvas)
            .cosmicDotBackdrop(ext.dotMatrix, ext.isLightMode)
    ) {
        // Header with quick + CREATE pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "MY WIDGETS",
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 24.sp,
                        color = ext.ink
                    )
                    Spacer(Modifier.width(7.dp))
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(ext.redAccent))
                }
                Text(
                    text = "${savedWidgets.size} SAVED · ${savedWidgets.count { it.appWidgetId > 0 }} PINNED TO HOME",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = ext.mutedInk
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(ext.ink)
                    .clickable(onClick = onCreateCustomWidget)
                    .padding(horizontal = 14.dp, vertical = 14.dp)
                    .testTag("header_create_widget_btn"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Make your own widget",
                    tint = ext.redAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "CREATE",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = ext.canvas
                )
            }
        }

        if (savedWidgets.isEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 128.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    MakeYourOwnWidgetCard(
                        onClick = onCreateCustomWidget,
                        isHero = true
                    )
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(ext.cardSurface)
                            .border(1.dp, ext.hairline, RoundedCornerShape(24.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "NO SAVED WIDGETS YET",
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 18.sp,
                            color = ext.ink
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Choose a template and tap Save to keep it here. You can edit it or pin it to your home screen later.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedInk
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = onBrowseCatalog,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("empty_browse_btn")
                        ) {
                            Text(
                                text = "BROWSE ${WidgetCatalog.allWidgets.size} TEMPLATES",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = ext.ink
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 126.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "make_own_banner") {
                    MakeYourOwnWidgetCard(
                        onClick = onCreateCustomWidget,
                        isHero = false
                    )
                }

                item(key = "saved_list_bar") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SAVED DESIGNS (${savedWidgets.size})",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = ext.mutedInk
                        )
                        Text(
                            text = "CLEAR ALL",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = ext.redAccent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { clearAll.value = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("clear_all_saved_widgets_btn")
                        )
                    }
                }

                items(savedWidgets, key = { it.id }) { config ->
                    val isCustom = config.widgetTypeId == CUSTOM_BUILDER_TYPE_ID
                    val isPinned = config.appWidgetId > 0
                    val isInteractive = WidgetCatalog.resolveInteractiveAction(config) != WidgetInteractiveAction.NONE

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(ext.cardSurface)
                            .border(1.dp, ext.hairline, RoundedCornerShape(24.dp))
                            .padding(14.dp)
                            .testTag("saved_widget_${config.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = config.customName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ext.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (isCustom) {
                                        Spacer(Modifier.width(7.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(ext.pillSurface)
                                                .border(1.dp, ext.hairline, RoundedCornerShape(50))
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text("CUSTOM", fontFamily = JetBrainsMonoFontFamily, fontSize = 8.sp, color = ext.ink)
                                        }
                                    }
                                }
                                Text(
                                    text = "${config.themeMode.label.uppercase(Locale.US)} · ${config.gridSize.label}" +
                                        if (isInteractive) " · TAP WIDGET TO INTERACT" else "",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    color = ext.mutedInk
                                )
                            }
                            if (isPinned) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(ext.redAccent.copy(alpha = 0.14f))
                                        .clickable { onUnpin(config) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("unpin_saved_${config.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(ext.redAccent))
                                    Spacer(Modifier.width(5.dp))
                                    Text("PINNED · UNPIN", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = ext.redAccent)
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            val wFrac = when (config.gridSize) {
                                WidgetGridSize.SMALL_2X2 -> 0.54f
                                WidgetGridSize.WIDE_4X2 -> 1f
                                WidgetGridSize.LARGE_4X4 -> 0.80f
                            }
                            DotGridWidgetCard(
                                config = config,
                                snapshot = snapshot,
                                compactPreview = false,
                                onClick = {
                                    if (isInteractive) onInteract(config) else onEdit(config)
                                },
                                modifier = Modifier.fillMaxWidth(wFrac)
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(ext.pillSurface)
                                        .clickable { onEdit(config) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("edit_saved_${config.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Tune, contentDescription = stringResource(R.string.cd_edit_widget), tint = ext.ink, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(if (isCustom) "EDIT BUILD" else "CUSTOMIZE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.ink)
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(ext.ink)
                                        .clickable { onPin(config) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("pin_saved_${config.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.PushPin, contentDescription = stringResource(R.string.cd_pin_widget), tint = ext.redAccent, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("PIN", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.canvas)
                                }
                            }
                            Row {
                                IconButton(onClick = { onDuplicate(config) }, modifier = Modifier.testTag("dup_saved_${config.id}")) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = stringResource(R.string.cd_duplicate_widget), tint = ext.mutedInk, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { pendingDelete.value = config }, modifier = Modifier.testTag("del_saved_${config.id}")) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.cd_delete_widget), tint = ext.redAccent, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun MakeYourOwnWidgetCard(
    onClick: () -> Unit,
    isHero: Boolean
) {
    val ext = LocalDotGridColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(ext.cardSurface)
            .border(1.dp, ext.redAccent.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .testTag("create_custom_widget_btn")
    ) {
        DotGridBackdropCanvas(
            dotColor = ext.dotMatrix.copy(alpha = 0.5f),
            density = DotDensity.BALANCED,
            modifier = Modifier.matchParentSize()
        )
        Column(modifier = Modifier.padding(if (isHero) 20.dp else 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ext.redAccent.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(ext.redAccent))
                    Spacer(Modifier.width(6.dp))
                    Text("MODULAR STUDIO", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = ext.redAccent)
                }
                Text("16 ELEMENTS", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = ext.mutedInk)
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "BUILD FROM SCRATCH",
                fontFamily = DotMatrixFontFamily,
                fontSize = if (isHero) 24.sp else 20.sp,
                color = ext.ink
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Choose a layout, then tap each slot to add a clock, photo, battery level or text.",
                style = MaterialTheme.typography.bodyMedium,
                color = ext.mutedInk
            )

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ext.ink, contentColor = ext.canvas),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ext.redAccent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("BUILD CUSTOM WIDGET", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
            }
        }
    }
}
