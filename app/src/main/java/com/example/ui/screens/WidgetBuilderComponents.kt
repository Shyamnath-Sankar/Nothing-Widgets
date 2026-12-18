package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Timelapse
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CustomElementType
import com.example.model.CustomLayoutPreset
import com.example.model.DotDensity
import com.example.model.CustomWidgetBlueprint
import com.example.model.LiveSnapshot
import com.example.model.WidgetConfig
import com.example.model.WidgetGridSize
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalDotGridColors
import com.example.ui.widgets.DotGridBackdropCanvas
import com.example.ui.widgets.DotGridWidgetCard

internal fun elementIcon(type: CustomElementType): ImageVector = when (type) {
    CustomElementType.CLOCK_DIGITAL -> Icons.Default.AccessTime
    CustomElementType.CLOCK_ANALOG -> Icons.Default.Schedule
    CustomElementType.DATE_DAY -> Icons.Default.CalendarToday
    CustomElementType.BATTERY -> Icons.Default.BatteryChargingFull
    CustomElementType.STORAGE -> Icons.Default.SdStorage
    CustomElementType.RAM -> Icons.Default.Memory
    CustomElementType.WIFI_STATUS -> Icons.Default.Wifi
    CustomElementType.BLUETOOTH_STATUS -> Icons.Default.Bluetooth
    CustomElementType.AUDIO_EQ -> Icons.Default.Equalizer
    CustomElementType.LUNAR_PHASE -> Icons.Default.DarkMode
    CustomElementType.DAY_PROGRESS -> Icons.Default.Timelapse
    CustomElementType.CUSTOM_TEXT -> Icons.Default.TextFields
    CustomElementType.QUOTE -> Icons.Default.FormatQuote
    CustomElementType.PHOTO -> Icons.Default.Photo
    CustomElementType.COUNTER -> Icons.Default.AddCircleOutline
    CustomElementType.COUNTDOWN -> Icons.Default.Event
}

@Composable
internal fun BuilderInteractiveStage(
    draft: WidgetConfig,
    blueprint: CustomWidgetBlueprint,
    snapshot: LiveSnapshot,
    selectedSlotIndex: Int,
    showGuides: Boolean,
    onToggleGuides: () -> Unit,
    onSelectSlot: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalDotGridColors.current
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(ext.insetSurface)
            .border(1.dp, ext.hairline, RoundedCornerShape(26.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            DotGridBackdropCanvas(
                dotColor = ext.dotMatrix.copy(alpha = 0.45f),
                density = DotDensity.BALANCED,
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ext.redAccent)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (showGuides) "TAP ANY SLOT TO EDIT" else "PURE PREVIEW",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = ext.mutedInk
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ext.cardSurface)
                            .border(1.dp, ext.hairline, RoundedCornerShape(50))
                            .clickable { onToggleGuides() }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("builder_toggle_guides"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (showGuides) "GUIDES ON" else "GUIDES OFF",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = if (showGuides) ext.redAccent else ext.mutedInk
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                val widthFraction = when (draft.gridSize) {
                    WidgetGridSize.SMALL_2X2 -> 0.56f
                    WidgetGridSize.WIDE_4X2 -> 0.96f
                    WidgetGridSize.LARGE_4X4 -> 0.64f
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth(widthFraction)
                        .aspectRatio(draft.gridSize.aspectRatio)
                ) {
                    DotGridWidgetCard(
                        config = draft,
                        snapshot = snapshot,
                        compactPreview = false,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Direct slot tap overlay matching exact normalized slot rects
                    val outerPad = 8.dp
                    val availW = (maxWidth - outerPad * 2).coerceAtLeast(1.dp)
                    val availH = (maxHeight - outerPad * 2).coerceAtLeast(1.dp)
                    blueprint.layout.slots.forEachIndexed { idx, rect ->
                        val slotW = availW * (rect.right - rect.left)
                        val slotH = availH * (rect.bottom - rect.top)
                        val offX = outerPad + availW * rect.left
                        val offY = outerPad + availH * rect.top
                        val isSelected = idx == selectedSlotIndex
                        val outline = androidx.compose.animation.animateColorAsState(
                            if (isSelected) ext.redAccent else ext.ink.copy(alpha = 0.22f),
                            androidx.compose.animation.core.tween(TAP_MS), label = "Selected slot"
                        )

                        Box(
                            modifier = Modifier
                                .offset(x = offX, y = offY)
                                .size(width = slotW, height = slotH)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (showGuides) {
                                        Modifier.border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = outline.value,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectSlot(idx)
                                }
                                .testTag("builder_slot_hit_$idx")
                        ) {
                            if (showGuides && isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ext.redAccent)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 8.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun LayoutWireframeCard(
    preset: CustomLayoutPreset,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalDotGridColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) ext.ink else ext.cardSurface)
            .border(1.dp, if (selected) ext.redAccent else ext.hairline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag("layout_preset_${preset.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val fillCol = if (selected) ext.canvas.copy(alpha = 0.24f) else ext.pillSurface
        val strokeCol = if (selected) ext.redAccent else ext.mutedInk
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
        ) {
            val pad = 3.dp.toPx()
            val gap = 3.dp.toPx()
            val aw = size.width - pad * 2
            val ah = size.height - pad * 2
            preset.slots.forEachIndexed { idx, r ->
                val l = pad + r.left * aw + (if (r.left > 0.01f) gap / 2f else 0f)
                val t = pad + r.top * ah + (if (r.top > 0.01f) gap / 2f else 0f)
                val rt = pad + r.right * aw - (if (r.right < 0.99f) gap / 2f else 0f)
                val bt = pad + r.bottom * ah - (if (r.bottom < 0.99f) gap / 2f else 0f)
                drawRoundRect(
                    color = fillCol,
                    topLeft = Offset(l, t),
                    size = Size((rt - l).coerceAtLeast(2f), (bt - t).coerceAtLeast(2f)),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                drawRoundRect(
                    color = if (idx == 0 && selected) strokeCol else strokeCol.copy(alpha = 0.6f),
                    topLeft = Offset(l, t),
                    size = Size((rt - l).coerceAtLeast(2f), (bt - t).coerceAtLeast(2f)),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = preset.label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = if (selected) ext.canvas else ext.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun ElementPickerGrid(
    selected: CustomElementType,
    onSelect: (CustomElementType) -> Unit
) {
    val ext = LocalDotGridColors.current
    val rows = CustomElementType.entries.chunked(4)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { item ->
                    val isSelected = item == selected
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) ext.ink else ext.cardSurface)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) ext.redAccent else ext.hairline,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelect(item) }
                            .padding(vertical = 10.dp, horizontal = 4.dp)
                            .testTag("builder_el_${item.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = elementIcon(item),
                            contentDescription = item.shortLabel,
                            tint = if (isSelected) ext.redAccent else ext.ink,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = item.shortLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 8.sp,
                            color = if (isSelected) ext.canvas else ext.mutedInk,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                repeat(4 - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
internal fun BuilderSectionTitle(title: String, trailing: String = "") {
    val ext = LocalDotGridColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            color = ext.mutedInk
        )
        if (trailing.isNotEmpty()) {
            Text(
                text = trailing,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = ext.redAccent
            )
        }
    }
}
