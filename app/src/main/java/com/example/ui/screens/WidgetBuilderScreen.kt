package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CustomElementType
import com.example.model.CustomLayoutPreset
import com.example.model.CustomSlotConfig
import com.example.model.CustomTapAction
import com.example.model.CustomWidgetBlueprint
import com.example.model.DotDensity
import com.example.model.LiveSnapshot
import com.example.model.SlotAccentMode
import com.example.model.SlotAlignment
import com.example.model.SlotVisualStyle
import com.example.model.WidgetBorderStyle
import com.example.model.WidgetConfig
import com.example.model.WidgetGridSize
import com.example.model.WidgetThemeMode
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalDotGridColors
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class BuilderTab(val label: String, val icon: ImageVector) {
    LAYOUT("LAYOUT", Icons.Default.GridView),
    ELEMENTS("ELEMENTS", Icons.Default.Widgets),
    STYLE("STYLE", Icons.Default.Palette)
}

@Composable
fun WidgetBuilderScreen(
    draft: WidgetConfig,
    snapshot: LiveSnapshot,
    onBack: () -> Unit,
    onDraftChange: ((WidgetConfig) -> WidgetConfig) -> Unit,
    onImportPhoto: (Uri) -> Unit,
    onClearPhoto: () -> Unit,
    onReset: () -> Unit,
    onSave: () -> Unit,
    onPinToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalDotGridColors.current
    val haptics = LocalHapticFeedback.current
    var activeTab by remember { mutableStateOf(BuilderTab.ELEMENTS) }
    var selectedSlotIndex by remember { mutableIntStateOf(0) }
    var showGuides by remember { mutableStateOf(true) }

    val blueprint = remember(draft.customNote, draft.gridSize) {
        CustomWidgetBlueprint.fromJson(draft.customNote, draft.gridSize)
    }
    val slots = blueprint.normalizedSlots()
    val safeSlotIdx = selectedSlotIndex.coerceIn(0, (slots.size - 1).coerceAtLeast(0))
    val activeSlot = slots.getOrElse(safeSlotIdx) { CustomSlotConfig() }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onImportPhoto(uri) }

    fun commitBlueprint(transform: (CustomWidgetBlueprint) -> CustomWidgetBlueprint) {
        onDraftChange { cur ->
            val currentBp = CustomWidgetBlueprint.fromJson(cur.customNote, cur.gridSize)
            val updatedBp = transform(currentBp).let { it.copy(slots = it.normalizedSlots()) }
            cur.copy(customNote = updatedBp.toJson())
        }
    }

    fun updateActiveSlot(transform: (CustomSlotConfig) -> CustomSlotConfig) {
        commitBlueprint { bp ->
            val list = bp.normalizedSlots().toMutableList()
            if (safeSlotIdx in list.indices) {
                list[safeSlotIdx] = transform(list[safeSlotIdx])
            }
            bp.copy(slots = list)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ext.canvas)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("builder_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = ext.ink)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "WIDGET BUILDER",
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 18.sp,
                            color = ext.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(ext.redAccent))
                    }
                    Text(
                        text = "${draft.gridSize.label} · ${blueprint.layout.label} · ${slots.size} ${if (slots.size == 1) "SLOT" else "SLOTS"}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = ext.mutedInk
                    )
                }
            }
            IconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    selectedSlotIndex = 0
                    onReset()
                },
                modifier = Modifier.testTag("builder_reset_btn")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset builder", tint = ext.mutedInk, modifier = Modifier.size(20.dp))
            }
        }

        // Pinned Interactive Live Preview Stage
        BuilderInteractiveStage(
            draft = draft,
            blueprint = blueprint,
            snapshot = snapshot,
            selectedSlotIndex = safeSlotIdx,
            showGuides = showGuides,
            onToggleGuides = { showGuides = !showGuides },
            onSelectSlot = { idx ->
                selectedSlotIndex = idx
                activeTab = BuilderTab.ELEMENTS
            }
        )

        // Slot Selector Strip + 1-Tap Swap
        if (slots.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(slots) { idx, slot ->
                        val selected = idx == safeSlotIdx
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) ext.ink else ext.cardSurface)
                                .border(1.dp, if (selected) ext.redAccent else ext.hairline, RoundedCornerShape(50))
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedSlotIndex = idx
                                    activeTab = BuilderTab.ELEMENTS
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("builder_slot_pill_$idx"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Slot ${idx + 1} · ${slot.element.shortLabel}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                color = if (selected) ext.canvas else ext.mutedInk
                            )
                        }
                    }
                }
                Spacer(Modifier.width(6.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ext.pillSurface)
                        .border(1.dp, ext.hairline, RoundedCornerShape(50))
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val nextIdx = (safeSlotIdx + 1) % slots.size
                            commitBlueprint { bp ->
                                val list = bp.normalizedSlots().toMutableList()
                                val tmp = list[safeSlotIdx]
                                list[safeSlotIdx] = list[nextIdx]
                                list[nextIdx] = tmp
                                bp.copy(slots = list)
                            }
                            selectedSlotIndex = nextIdx
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("builder_swap_slot"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = "Swap slot", tint = ext.ink, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("SWAP", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = ext.ink)
                }
            }
        } else {
            Spacer(Modifier.height(8.dp))
        }

        // 3-Tab Segmented Navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ext.cardSurface)
                .border(1.dp, ext.hairline, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            BuilderTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) ext.ink else Color.Transparent)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activeTab = tab
                        }
                        .padding(vertical = 9.dp)
                        .testTag("builder_tab_${tab.name.lowercase()}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) ext.redAccent else ext.mutedInk,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = tab.label,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = if (selected) ext.canvas else ext.mutedInk
                    )
                }
            }
        }

        // Scrollable Specification Panel (Preview remains pinned!)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (activeTab) {
                BuilderTab.LAYOUT -> {
                    item {
                        BuilderSectionTitle("WIDGET NAME")
                        OutlinedTextField(
                            value = draft.customName,
                            onValueChange = { v -> onDraftChange { it.copy(customName = v.take(28)) } },
                            singleLine = true,
                            placeholder = { Text("My Custom Widget", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ext.redAccent,
                                unfocusedBorderColor = ext.hairline,
                                focusedTextColor = ext.ink,
                                unfocusedTextColor = ext.ink
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("builder_name_input")
                        )
                    }

                    item {
                        BuilderSectionTitle("WIDGET SIZE", draft.gridSize.label)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            WidgetGridSize.entries.forEach { size ->
                                val selected = draft.gridSize == size
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) ext.ink else ext.cardSurface)
                                        .border(1.dp, if (selected) ext.redAccent else ext.hairline, RoundedCornerShape(14.dp))
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onDraftChange { cur ->
                                                val bp = CustomWidgetBlueprint.fromJson(cur.customNote, cur.gridSize)
                                                val nextLayout = if (size in bp.layout.supportedSizes) {
                                                    bp.layout
                                                } else {
                                                    CustomLayoutPreset.defaultForSize(size)
                                                }
                                                val nextBp = bp.copy(layout = nextLayout).let { it.copy(slots = it.normalizedSlots()) }
                                                cur.copy(gridSize = size, customNote = nextBp.toJson())
                                            }
                                            selectedSlotIndex = 0
                                        }
                                        .padding(vertical = 12.dp)
                                        .testTag("builder_size_${size.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = size.label,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = if (selected) ext.canvas else ext.ink
                                    )
                                }
                            }
                        }
                    }

                    item {
                        val presets = CustomLayoutPreset.forSize(draft.gridSize)
                        BuilderSectionTitle("SLOT LAYOUT", "${presets.size} GRIDS")
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            presets.chunked(3).forEach { rowPresets ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowPresets.forEach { preset ->
                                        LayoutWireframeCard(
                                            preset = preset,
                                            selected = blueprint.layout == preset,
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                commitBlueprint { bp ->
                                                    bp.copy(
                                                        layout = preset,
                                                        showSlotCards = if (preset == CustomLayoutPreset.SINGLE) false else bp.showSlotCards
                                                    )
                                                }
                                                selectedSlotIndex = 0
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(3 - rowPresets.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }

                    if (slots.size > 1) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ext.cardSurface)
                                    .border(1.dp, ext.hairline, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("SEPARATE SLOT TILES", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = ext.ink)
                                    Text("Give each slot its own background", fontSize = 11.sp, color = ext.mutedInk)
                                }
                                Switch(
                                    checked = blueprint.showSlotCards,
                                    onCheckedChange = { checked -> commitBlueprint { it.copy(showSlotCards = checked) } },
                                    colors = SwitchDefaults.colors(checkedTrackColor = ext.redAccent, checkedThumbColor = Color.White)
                                )
                            }
                        }
                    }
                }

                BuilderTab.ELEMENTS -> {
                    item {
                        BuilderSectionTitle(
                            title = "CHOOSE CONTENT FOR SLOT ${safeSlotIdx + 1}",
                            trailing = activeSlot.element.shortLabel
                        )
                        ElementPickerGrid(
                            selected = activeSlot.element,
                            onSelect = { el ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                updateActiveSlot { slot ->
                                    slot.copy(
                                        element = el,
                                        label = el.defaultTitle,
                                        textValue = if (el == CustomElementType.CUSTOM_TEXT && slot.textValue.isBlank()) {
                                            "Less noise. More signal."
                                        } else {
                                            slot.textValue
                                        }
                                    )
                                }
                            }
                        )
                    }

                    // Per-Slot Style / Accent / Alignment Controls
                    item {
                        BuilderSectionTitle("SLOT ${safeSlotIdx + 1} APPEARANCE")
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(ext.cardSurface)
                                .border(1.dp, ext.hairline, RoundedCornerShape(18.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                SlotVisualStyle.entries.forEach { st ->
                                    val sel = activeSlot.style == st
                                    val styleText = if (activeSlot.element == CustomElementType.PHOTO) {
                                        when (st) {
                                            SlotVisualStyle.CLASSIC -> "SQUARE"
                                            SlotVisualStyle.MATRIX -> "CIRCLE"
                                            SlotVisualStyle.MINIMAL -> "CLEAN"
                                        }
                                    } else st.label
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (sel) ext.ink else ext.pillSurface)
                                            .clickable { updateActiveSlot { it.copy(style = st) } }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(styleText, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = if (sel) ext.canvas else ext.ink)
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                SlotAccentMode.entries.forEach { ac ->
                                    val sel = activeSlot.accent == ac
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (sel) (if (ac == SlotAccentMode.RED_ACCENT) ext.redAccent else ext.ink) else ext.pillSurface)
                                            .clickable { updateActiveSlot { it.copy(accent = ac) } }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            ac.label,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 9.sp,
                                            color = if (sel) (if (ac == SlotAccentMode.RED_ACCENT) Color.White else ext.canvas) else ext.ink
                                        )
                                    }
                                }
                                SlotAlignment.entries.forEach { al ->
                                    val sel = activeSlot.alignment == al
                                    Box(
                                        modifier = Modifier
                                            .weight(0.85f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (sel) ext.ink else ext.pillSurface)
                                            .clickable { updateActiveSlot { it.copy(alignment = al) } }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(al.label, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = if (sel) ext.canvas else ext.ink)
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = activeSlot.label,
                                onValueChange = { v -> updateActiveSlot { it.copy(label = v.take(16)) } },
                                label = { Text("SLOT TITLE", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ext.redAccent,
                                    unfocusedBorderColor = ext.hairline,
                                    focusedTextColor = ext.ink,
                                    unfocusedTextColor = ext.ink
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Context-specific slot fields
                            when (activeSlot.element) {
                                CustomElementType.CUSTOM_TEXT -> {
                                    OutlinedTextField(
                                        value = activeSlot.textValue,
                                        onValueChange = { v -> updateActiveSlot { it.copy(textValue = v.take(80)) } },
                                        label = { Text("CUSTOM TEXT", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp) },
                                        maxLines = 2,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = ext.redAccent,
                                            unfocusedBorderColor = ext.hairline,
                                            focusedTextColor = ext.ink,
                                            unfocusedTextColor = ext.ink
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                CustomElementType.PHOTO -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = {
                                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ext.ink, contentColor = ext.canvas),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (draft.photoPath.isBlank()) "PICK PHOTO" else "CHANGE PHOTO", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp)
                                        }
                                        if (draft.photoPath.isNotBlank()) {
                                            IconButton(onClick = onClearPhoto) {
                                                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove photo", tint = ext.redAccent)
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("HIGH-CONTRAST MONOCHROME", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.ink)
                                        Switch(
                                            checked = draft.monochromePhoto,
                                            onCheckedChange = { c -> onDraftChange { it.copy(monochromePhoto = c) } },
                                            colors = SwitchDefaults.colors(checkedTrackColor = ext.redAccent, checkedThumbColor = Color.White)
                                        )
                                    }
                                }

                                CustomElementType.COUNTER -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("DAILY GOAL: ${draft.goalValue}", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.ink)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            IconButton(onClick = { onDraftChange { it.copy(goalValue = (it.goalValue - 1).coerceAtLeast(1)) } }) {
                                                Icon(Icons.Default.Remove, contentDescription = "Decrease goal", tint = ext.ink)
                                            }
                                            IconButton(onClick = { onDraftChange { it.copy(goalValue = (it.goalValue + 1).coerceAtMost(50)) } }) {
                                                Icon(Icons.Default.Add, contentDescription = "Increase goal", tint = ext.ink)
                                            }
                                        }
                                    }
                                }

                                CustomElementType.COUNTDOWN -> {
                                    val days = (abs(draft.targetEpochMillis - snapshot.nowMillis) / 86_400_000L).toInt()
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("TARGET: IN $days DAYS", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.ink)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            IconButton(onClick = {
                                                onDraftChange { it.copy(targetEpochMillis = System.currentTimeMillis() + ((days - 1).coerceAtLeast(1) * 86_400_000L)) }
                                            }) {
                                                Icon(Icons.Default.Remove, contentDescription = "Subtract day", tint = ext.ink)
                                            }
                                            IconButton(onClick = {
                                                onDraftChange { it.copy(targetEpochMillis = System.currentTimeMillis() + ((days + 7).coerceAtMost(365) * 86_400_000L)) }
                                            }) {
                                                Icon(Icons.Default.Add, contentDescription = "Add week", tint = ext.ink)
                                            }
                                        }
                                    }
                                }

                                CustomElementType.CLOCK_DIGITAL -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("24-HOUR FORMAT", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.ink)
                                        Switch(
                                            checked = draft.use24Hour,
                                            onCheckedChange = { c -> onDraftChange { it.copy(use24Hour = c) } },
                                            colors = SwitchDefaults.colors(checkedTrackColor = ext.redAccent, checkedThumbColor = Color.White)
                                        )
                                    }
                                }

                                CustomElementType.QUOTE -> {
                                    val decks = listOf("STOIC", "DESIGN", "ZEN", "CRAFT", "DISCIPLINE", "HAIKU")
                                    val curDeck = activeSlot.textValue.ifBlank { "STOIC" }.uppercase(Locale.US)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(decks) { deck ->
                                            val sel = curDeck == deck
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(if (sel) ext.ink else ext.pillSurface)
                                                    .clickable { updateActiveSlot { it.copy(textValue = deck, label = deck) } }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(deck, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = if (sel) ext.canvas else ext.ink)
                                            }
                                        }
                                    }
                                }

                                else -> Unit
                            }
                        }
                    }
                }

                BuilderTab.STYLE -> {
                    item {
                        BuilderSectionTitle("SURFACE THEME", draft.themeMode.label.uppercase(Locale.US))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(WidgetThemeMode.entries) { mode ->
                                val selected = draft.themeMode == mode
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) ext.ink else ext.cardSurface)
                                        .border(1.dp, if (selected) ext.redAccent else ext.hairline, RoundedCornerShape(50))
                                        .clickable { onDraftChange { it.copy(themeMode = mode) } }
                                        .padding(horizontal = 14.dp, vertical = 9.dp)
                                ) {
                                    Text(mode.label.uppercase(Locale.US), fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = if (selected) ext.canvas else ext.ink)
                                }
                            }
                        }
                    }

                    item {
                        BuilderSectionTitle("CORNER RADIUS", "${draft.cornerRadiusDp} DP")
                        Slider(
                            value = draft.cornerRadiusDp.toFloat(),
                            onValueChange = { v -> onDraftChange { it.copy(cornerRadiusDp = v.roundToInt()) } },
                            valueRange = 10f..32f,
                            colors = SliderDefaults.colors(
                                thumbColor = ext.redAccent,
                                activeTrackColor = ext.ink,
                                inactiveTrackColor = ext.hairline
                            )
                        )
                    }

                    item {
                        BuilderSectionTitle("BORDER & DOT BACKDROP")
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(ext.cardSurface)
                                .border(1.dp, ext.hairline, RoundedCornerShape(18.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                WidgetBorderStyle.entries.forEach { style ->
                                    val sel = draft.borderStyle == style
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (sel) ext.ink else ext.pillSurface)
                                            .clickable { onDraftChange { it.copy(borderStyle = style) } }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(style.label.uppercase(Locale.US), fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = if (sel) ext.canvas else ext.ink)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("DOT-MATRIX BACKDROP", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.ink)
                                Switch(
                                    checked = draft.showDotBackdrop,
                                    onCheckedChange = { c -> onDraftChange { it.copy(showDotBackdrop = c) } },
                                    colors = SwitchDefaults.colors(checkedTrackColor = ext.redAccent, checkedThumbColor = Color.White)
                                )
                            }

                            if (draft.showDotBackdrop) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    DotDensity.entries.forEach { d ->
                                        val sel = draft.dotDensity == d
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (sel) ext.ink else ext.pillSurface)
                                                .clickable { onDraftChange { it.copy(dotDensity = d) } }
                                                .padding(vertical = 7.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(d.label.uppercase(Locale.US), fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = if (sel) ext.canvas else ext.ink)
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("SIGNATURE RED ACCENT", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.ink)
                                Switch(
                                    checked = draft.showRedAccent,
                                    onCheckedChange = { c -> onDraftChange { it.copy(showRedAccent = c) } },
                                    colors = SwitchDefaults.colors(checkedTrackColor = ext.redAccent, checkedThumbColor = Color.White)
                                )
                            }
                        }
                    }

                    item {
                        BuilderSectionTitle("HOME SCREEN TAP ACTION", blueprint.tapAction.label)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CustomTapAction.entries) { tap ->
                                val sel = blueprint.tapAction == tap
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (sel) ext.ink else ext.cardSurface)
                                        .border(1.dp, if (sel) ext.redAccent else ext.hairline, RoundedCornerShape(50))
                                        .clickable { commitBlueprint { it.copy(tapAction = tap) } }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(tap.label, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = if (sel) ext.canvas else ext.ink)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }

        // Sticky Bottom Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ext.cardSurface)
                .border(1.dp, ext.hairline)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSave()
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(0.95f)
                    .height(50.dp)
                    .testTag("builder_save_btn")
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = ext.ink, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("SAVE", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = ext.ink)
            }

            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onPinToHome()
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ext.ink, contentColor = ext.canvas),
                modifier = Modifier
                    .weight(1.35f)
                    .height(50.dp)
                    .testTag("builder_pin_btn")
            ) {
                Icon(Icons.Default.PushPin, contentDescription = null, tint = ext.redAccent, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("PIN TO HOME", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
            }
        }
    }
}
