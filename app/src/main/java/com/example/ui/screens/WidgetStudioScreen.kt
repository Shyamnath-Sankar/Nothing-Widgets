package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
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
import com.example.model.DotDensity
import com.example.model.LiveSnapshot
import com.example.model.WidgetBorderStyle
import com.example.model.WidgetCatalog
import com.example.model.WidgetCategory
import com.example.model.WidgetConfig
import com.example.model.WidgetCustomFieldType
import com.example.model.WidgetGridSize
import com.example.model.WidgetInteractiveAction
import com.example.model.WidgetSpec
import com.example.model.WidgetThemeMode
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalDotGridColors
import com.example.ui.widgets.DotGridBackdropCanvas
import com.example.ui.widgets.DotGridWidgetCard
import java.util.Locale
import kotlin.math.roundToInt

private enum class StudioTab(val label: String, val icon: ImageVector) {
    STYLE("STYLE", Icons.Default.Palette),
    FRAME("FRAME", Icons.Default.GridView),
    CONTENT("CONTENT", Icons.Default.EditNote)
}

private data class StudioPresetStyle(
    val id: String,
    val label: String,
    val bgSwatch: Color,
    val inkSwatch: Color,
    val hasRedDot: Boolean,
    val apply: (WidgetConfig) -> WidgetConfig
)

private val CuratedStudioPresets = listOf(
    StudioPresetStyle(
        id = "nothing_dark",
        label = "NOTHING DARK",
        bgSwatch = Color(0xFF1A1A1C),
        inkSwatch = Color(0xFFF5F5F2),
        hasRedDot = true
    ) {
        it.copy(
            themeMode = WidgetThemeMode.DARK,
            cornerRadiusDp = 24,
            backgroundOpacity = 1.0f,
            dotDensity = DotDensity.BALANCED,
            borderStyle = WidgetBorderStyle.HAIRLINE,
            showRedAccent = true,
            showDotBackdrop = true
        )
    },
    StudioPresetStyle(
        id = "oled_stealth",
        label = "OLED STEALTH",
        bgSwatch = Color(0xFF000000),
        inkSwatch = Color(0xFFE8E8E4),
        hasRedDot = true
    ) {
        it.copy(
            themeMode = WidgetThemeMode.OLED_NIGHT,
            cornerRadiusDp = 26,
            backgroundOpacity = 1.0f,
            dotDensity = DotDensity.COMPACT,
            borderStyle = WidgetBorderStyle.HAIRLINE,
            showRedAccent = true,
            showDotBackdrop = false
        )
    },
    StudioPresetStyle(
        id = "paper_mono",
        label = "PAPER MONO",
        bgSwatch = Color(0xFFF4F4F0),
        inkSwatch = Color(0xFF141414),
        hasRedDot = true
    ) {
        it.copy(
            themeMode = WidgetThemeMode.LIGHT,
            cornerRadiusDp = 24,
            backgroundOpacity = 1.0f,
            dotDensity = DotDensity.BALANCED,
            borderStyle = WidgetBorderStyle.HAIRLINE,
            showRedAccent = true,
            showDotBackdrop = true
        )
    },
    StudioPresetStyle(
        id = "ghost_glass",
        label = "GHOST GLASS",
        bgSwatch = Color(0xFF28282B),
        inkSwatch = Color(0xFFFFFFFF),
        hasRedDot = true
    ) {
        it.copy(
            themeMode = WidgetThemeMode.DARK,
            cornerRadiusDp = 28,
            backgroundOpacity = 0.65f,
            dotDensity = DotDensity.EXPRESSIVE,
            borderStyle = WidgetBorderStyle.HAIRLINE,
            showRedAccent = true,
            showDotBackdrop = true
        )
    },
    StudioPresetStyle(
        id = "pure_bw",
        label = "PURE B&W",
        bgSwatch = Color(0xFF121212),
        inkSwatch = Color(0xFFFFFFFF),
        hasRedDot = false
    ) {
        it.copy(
            themeMode = WidgetThemeMode.OLED_NIGHT,
            cornerRadiusDp = 20,
            backgroundOpacity = 1.0f,
            dotDensity = DotDensity.BALANCED,
            borderStyle = WidgetBorderStyle.DOT_FRAME,
            showRedAccent = false,
            showDotBackdrop = true
        )
    }
)

private val QuickQuoteStarters = listOf(
    "Less noise. More signal." to "ANYWIDGETS",
    "Good design is as little design as possible." to "DIETER RAMS",
    "Discipline is choosing what you want most." to "STOIC ETHOS",
    "Make technology feel calm and honest." to "MINIMALISM"
)

@Composable
fun WidgetStudioScreen(
    draft: WidgetConfig,
    snapshot: LiveSnapshot,
    onBack: () -> Unit,
    onDraftChange: ((WidgetConfig) -> WidgetConfig) -> Unit,
    onImportPhoto: (Uri) -> Unit,
    onClearPhoto: () -> Unit,
    onReset: () -> Unit,
    onInteractPreview: () -> Unit,
    onSave: () -> Unit,
    onPinToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalDotGridColors.current
    val haptic = LocalHapticFeedback.current
    val spec = remember(draft.widgetTypeId) { WidgetCatalog.getSpec(draft.widgetTypeId) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportPhoto(uri)
    }

    var activeTab by remember(draft.widgetTypeId) { mutableStateOf(StudioTab.STYLE) }
    var stageBackdrop by remember { mutableIntStateOf(1) } // 0 = OLED, 1 = DARK, 2 = PAPER

    val stageBg by animateColorAsState(
        targetValue = when (stageBackdrop) {
            0 -> Color(0xFF000000)
            1 -> Color(0xFF18181A)
            else -> Color(0xFFE7E7E2)
        },
        animationSpec = tween(220),
        label = "studio_stage_bg"
    )
    val stageDot by animateColorAsState(
        targetValue = if (stageBackdrop == 2) Color(0xFFC2C2BA) else Color(0xFF2D2D30),
        animationSpec = tween(220),
        label = "studio_stage_dot"
    )
    val stageHeight by animateDpAsState(
        targetValue = if (draft.gridSize == WidgetGridSize.LARGE_4X4) 226.dp else 202.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "studio_stage_height"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ext.canvas)
    ) {
        // =========================================================================
        // 1. FIXED TOP STUDIO BAR (never scrolls)
        // =========================================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("studio_back_btn")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = ext.ink
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spec.name.uppercase(Locale.US),
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 17.sp,
                        color = ext.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "#%03d · %s · %s",
                            spec.number,
                            spec.category.displayName.uppercase(Locale.US),
                            draft.gridSize.label
                        ),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = ext.mutedInk
                    )
                }
            }
            Row(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(ext.cardSurface)
                    .border(1.dp, ext.hairline, RoundedCornerShape(50))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onReset()
                    }
                    .padding(horizontal = 11.dp, vertical = 7.dp)
                    .testTag("studio_reset_btn"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset defaults", tint = ext.mutedInk, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("RESET", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = ext.ink)
            }
        }

        // =========================================================================
        // 2. PINNED STATIONARY LIVE WIDGET PREVIEW STAGE (NEVER MOVES WHEN SCROLLING!)
        // =========================================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(stageHeight)
                .clip(RoundedCornerShape(28.dp))
                .background(stageBg)
                .border(1.dp, ext.hairline, RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            DotGridBackdropCanvas(dotColor = stageDot, density = DotDensity.BALANCED)

            // Top-left wallpaper backdrop switcher
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.60f))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                listOf("OLED", "DARK", "PAPER").forEachIndexed { idx, label ->
                    val active = stageBackdrop == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) Color.White else Color.Transparent)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                stageBackdrop = idx
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("stage_bg_$idx")
                    ) {
                        Text(
                            text = label,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 8.sp,
                            color = if (active) Color.Black else Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }

            // Top-right live interactive pill
            if (spec.interactiveAction != WidgetInteractiveAction.NONE) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.62f))
                        .border(1.dp, ext.redAccent.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onInteractPreview()
                        }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.TouchApp, contentDescription = null, tint = ext.redAccent, modifier = Modifier.size(11.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("TAP TO TEST", fontFamily = JetBrainsMonoFontFamily, fontSize = 8.sp, color = Color.White)
                }
            }

            // Stationary centered live widget preview
            val wFrac = when (draft.gridSize) {
                WidgetGridSize.SMALL_2X2 -> 0.44f
                WidgetGridSize.WIDE_4X2 -> 0.86f
                WidgetGridSize.LARGE_4X4 -> 0.52f
            }

            DotGridWidgetCard(
                config = draft,
                snapshot = snapshot,
                compactPreview = false,
                onClick = if (spec.interactiveAction != WidgetInteractiveAction.NONE) {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onInteractPreview()
                    }
                } else null,
                modifier = Modifier
                    .padding(top = 34.dp, bottom = 10.dp)
                    .fillMaxWidth(wFrac)
                    .shadow(10.dp, RoundedCornerShape(draft.cornerRadiusDp.coerceIn(10, 32).dp))
                    .testTag("studio_live_preview")
            )
        }

        Spacer(Modifier.height(10.dp))

        // =========================================================================
        // 3. PINNED SEGMENTED SPECIFICATION TABS (STYLE · FRAME · CONTENT)
        // =========================================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(50))
                .background(ext.cardSurface)
                .border(1.dp, ext.hairline, RoundedCornerShape(50))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StudioTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) ext.ink else Color.Transparent)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activeTab = tab
                        }
                        .padding(vertical = 9.dp)
                        .testTag("studio_tab_${tab.name.lowercase()}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selected) {
                        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(ext.redAccent))
                        Spacer(Modifier.width(5.dp))
                    } else {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = ext.mutedInk,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        text = tab.label,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        color = if (selected) ext.canvas else ext.mutedInk
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // =========================================================================
        // 4. SCROLLABLE SPECIFICATIONS PANE (ONLY THIS AREA SCROLLS!)
        // =========================================================================
        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn(tween(170)) togetherWith fadeOut(tween(120)) },
            label = "studio_specs_pane",
            modifier = Modifier.weight(1f)
        ) { tab ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (tab) {
                    StudioTab.STYLE -> {
                        // Curated 1-Tap Style Presets
                        item(key = "style_presets") {
                            StudioSectionCard(title = "1-TAP CURATED STYLES", icon = Icons.Default.AutoAwesome) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(CuratedStudioPresets, key = { it.id }) { preset ->
                                        Column(
                                            modifier = Modifier
                                                .width(102.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(ext.pillSurface)
                                                .border(1.dp, ext.hairline, RoundedCornerShape(16.dp))
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onDraftChange(preset.apply)
                                                }
                                                .padding(10.dp)
                                                .testTag("studio_preset_${preset.id}"),
                                            horizontalAlignment = Alignment.Start
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(34.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(preset.bgSwatch)
                                                    .border(1.dp, ext.hairline, RoundedCornerShape(10.dp))
                                                    .padding(7.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.CenterStart)
                                                        .width(26.dp)
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(50))
                                                        .background(preset.inkSwatch)
                                                )
                                                if (preset.hasRedDot) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(ext.redAccent)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(7.dp))
                                            Text(
                                                text = preset.label,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 8.5.sp,
                                                color = ext.ink,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Visual Surface & Nighting Swatch Selector
                        item(key = "theme_mode") {
                            StudioSectionCard(title = "SURFACE & NIGHTING MODE") {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(WidgetThemeMode.entries) { mode ->
                                        val selected = draft.themeMode == mode
                                        val swatchBg = when (mode) {
                                            WidgetThemeMode.LIGHT -> Color(0xFFF3F3EE)
                                            WidgetThemeMode.DARK -> Color(0xFF1A1A1C)
                                            WidgetThemeMode.OLED_NIGHT -> Color(0xFF000000)
                                            WidgetThemeMode.AUTO_NIGHT -> Color(0xFF0C0C10)
                                            WidgetThemeMode.SYSTEM -> Color(0xFF2B2B2E)
                                        }
                                        val swatchDot = when (mode) {
                                            WidgetThemeMode.LIGHT -> Color(0xFF141414)
                                            else -> Color(0xFFF3F3EE)
                                        }
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(if (selected) ext.ink else ext.pillSurface)
                                                .border(
                                                    width = if (selected) 1.5.dp else 1.dp,
                                                    color = if (selected) ext.redAccent else ext.hairline,
                                                    shape = RoundedCornerShape(50)
                                                )
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onDraftChange { it.copy(themeMode = mode) }
                                                }
                                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                                .testTag("studio_theme_${mode.name.lowercase()}"),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(swatchBg)
                                                    .border(1.dp, swatchDot.copy(alpha = 0.5f), CircleShape)
                                            )
                                            Spacer(Modifier.width(7.dp))
                                            Text(
                                                text = mode.label.uppercase(Locale.US),
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 10.sp,
                                                color = if (selected) ext.canvas else ext.ink
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Auto-Night switches automatically to zero-glare OLED Night during your scheduled night hours.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedInk
                                )
                            }
                        }

                        // Accent & Display Toggles
                        item(key = "accent_switches") {
                            StudioSectionCard(title = "DISPLAY & ACCENT CONTROLS") {
                                StudioSwitchRow(
                                    title = "Signature Red Accent Dot",
                                    subtitle = "Disable for pure black & white monochrome",
                                    checked = draft.showRedAccent,
                                    onCheckedChange = { v -> onDraftChange { it.copy(showRedAccent = v) } },
                                    tag = "switch_red_accent"
                                )
                                StudioSwitchRow(
                                    title = "Dot-Matrix Surface Grid",
                                    subtitle = "Subtle tactile micro-dot background texture",
                                    checked = draft.showDotBackdrop,
                                    onCheckedChange = { v -> onDraftChange { it.copy(showDotBackdrop = v) } },
                                    tag = "switch_dot_backdrop"
                                )
                                StudioSwitchRow(
                                    title = "24-Hour Clock Format",
                                    subtitle = "Overrides default time format on this widget",
                                    checked = draft.use24Hour,
                                    onCheckedChange = { v -> onDraftChange { it.copy(use24Hour = v) } },
                                    tag = "switch_24h"
                                )
                            }
                        }
                    }

                    StudioTab.FRAME -> {
                        // Grid Footprint Cards with mini aspect diagrams
                        item(key = "grid_footprint") {
                            StudioSectionCard(title = "HOME SCREEN GRID FOOTPRINT") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    WidgetGridSize.entries.forEach { size ->
                                        val selected = draft.gridSize == size
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(if (selected) ext.ink else ext.pillSurface)
                                                .border(
                                                    width = if (selected) 1.5.dp else 1.dp,
                                                    color = if (selected) ext.redAccent else ext.hairline,
                                                    shape = RoundedCornerShape(16.dp)
                                                )
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onDraftChange { it.copy(gridSize = size) }
                                                }
                                                .padding(vertical = 12.dp)
                                                .testTag("studio_size_${size.name.lowercase()}"),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            val boxW = if (size == WidgetGridSize.SMALL_2X2) 18.dp else 30.dp
                                            val boxH = if (size == WidgetGridSize.LARGE_4X4) 26.dp else 16.dp
                                            Box(
                                                modifier = Modifier
                                                    .size(width = boxW, height = boxH)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .border(
                                                        1.5.dp,
                                                        if (selected) ext.redAccent else ext.mutedInk,
                                                        RoundedCornerShape(4.dp)
                                                    )
                                            )
                                            Spacer(Modifier.height(6.dp))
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
                        }

                        // Quantized Lag-Free Geometry Sliders
                        item(key = "geometry_sliders") {
                            StudioSectionCard(title = "CORNER GEOMETRY & TRANSPARENCY") {
                                StudioSliderRow(
                                    label = "CORNER RADIUS",
                                    valueText = "${draft.cornerRadiusDp} DP",
                                    value = draft.cornerRadiusDp.toFloat(),
                                    range = 10f..32f,
                                    steps = 21,
                                    onValueChange = { v ->
                                        val snapped = v.roundToInt().coerceIn(10, 32)
                                        if (snapped != draft.cornerRadiusDp) {
                                            onDraftChange { it.copy(cornerRadiusDp = snapped) }
                                        }
                                    }
                                )

                                Spacer(Modifier.height(10.dp))

                                StudioSliderRow(
                                    label = "SURFACE OPACITY",
                                    valueText = "${(draft.backgroundOpacity * 100).roundToInt()}%",
                                    value = draft.backgroundOpacity,
                                    range = 0.40f..1.0f,
                                    steps = 11,
                                    onValueChange = { v ->
                                        val snapped = ((v * 20f).roundToInt() / 20f).coerceIn(0.40f, 1.0f)
                                        if (snapped != draft.backgroundOpacity) {
                                            onDraftChange { it.copy(backgroundOpacity = snapped) }
                                        }
                                    }
                                )
                            }
                        }

                        // Dot Density & Border Style
                        item(key = "matrix_border") {
                            StudioSectionCard(title = "DOT MATRIX & FRAME BORDER") {
                                Text("DOT GRID DENSITY", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.mutedInk)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DotDensity.entries.forEach { density ->
                                        StudioPillOption(
                                            label = density.label,
                                            selected = draft.dotDensity == density,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onDraftChange { it.copy(dotDensity = density) }
                                            },
                                            tag = "studio_density_${density.name.lowercase()}",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(14.dp))
                                Text("FRAME BORDER", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.mutedInk)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    WidgetBorderStyle.entries.forEach { style ->
                                        StudioPillOption(
                                            label = style.label,
                                            selected = draft.borderStyle == style,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onDraftChange { it.copy(borderStyle = style) }
                                            },
                                            tag = "studio_border_${style.name.lowercase()}",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    StudioTab.CONTENT -> {
                        // Live Interactive Behavior Card
                        if (spec.interactiveAction != WidgetInteractiveAction.NONE) {
                            item(key = "interactive_test") {
                                InteractiveBehaviorCard(
                                    spec = spec,
                                    onTestAction = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onInteractPreview()
                                    }
                                )
                            }
                        }

                        // Widget-Specific Content & Presets Editor
                        item(key = "widget_specific_content") {
                            StudioSectionCard(title = "INDIVIDUAL WIDGET CONTENT") {
                                StudioTextField(
                                    label = "Preset Name (My Widgets)",
                                    value = draft.customName,
                                    onValueChange = { v -> onDraftChange { it.copy(customName = v) } },
                                    tag = "input_preset_name"
                                )

                                when (spec.customFieldType) {
                                    WidgetCustomFieldType.PHOTO_PICKER,
                                    WidgetCustomFieldType.PHOTO_AND_QUOTE -> {
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            text = "PHOTO STUDIO (ZERO-PERMISSION ANDROID PHOTO PICKER)",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 9.sp,
                                            color = ext.mutedInk
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    photoPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = ext.ink, contentColor = ext.canvas),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("studio_pick_photo_btn")
                                            ) {
                                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = if (draft.photoPath.isBlank()) "PICK PHOTO" else "CHANGE PHOTO",
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 10.sp
                                                )
                                            }
                                            if (draft.photoPath.isNotBlank()) {
                                                OutlinedButton(
                                                    onClick = onClearPhoto,
                                                    shape = RoundedCornerShape(14.dp),
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("studio_clear_photo_btn")
                                                ) {
                                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Clear photo", tint = ext.redAccent, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                        if (draft.widgetTypeId == "studio_photo_mono" || draft.widgetTypeId == "studio_photo_quote") {
                                            Spacer(Modifier.height(10.dp))
                                            Text("PHOTO SHAPE", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = ext.mutedInk)
                                            Spacer(Modifier.height(6.dp))
                                            val isCircle = (draft.bitmaskState and 1) == 1
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                StudioPillOption(
                                                    label = "SQUARE FRAME",
                                                    selected = !isCircle,
                                                    onClick = { onDraftChange { it.copy(bitmaskState = it.bitmaskState and 1.inv()) } },
                                                    tag = "photo_shape_square",
                                                    modifier = Modifier.weight(1f)
                                                )
                                                StudioPillOption(
                                                    label = "CIRCLE APERTURE",
                                                    selected = isCircle,
                                                    onClick = { onDraftChange { it.copy(bitmaskState = it.bitmaskState or 1) } },
                                                    tag = "photo_shape_circle",
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        StudioSwitchRow(
                                            title = "Monochrome B&W Film Filter",
                                            subtitle = "Turn off to show original photo colors",
                                            checked = draft.monochromePhoto,
                                            onCheckedChange = { v -> onDraftChange { it.copy(monochromePhoto = v) } },
                                            tag = "switch_monochrome_photo"
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        StudioTextField(
                                            label = "Studio Caption / Stamp",
                                            value = draft.customTitle,
                                            onValueChange = { v -> onDraftChange { it.copy(customTitle = v) } },
                                            tag = "input_photo_caption"
                                        )
                                        if (spec.customFieldType == WidgetCustomFieldType.PHOTO_AND_QUOTE) {
                                            Spacer(Modifier.height(10.dp))
                                            Text("QUOTE DECK", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = ext.mutedInk)
                                            Spacer(Modifier.height(6.dp))
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                items(WidgetCatalog.quoteDeckLabels.indices.toList()) { idx ->
                                                    val lbl = WidgetCatalog.quoteDeckLabels[idx]
                                                    StudioPillOption(
                                                        label = lbl,
                                                        selected = draft.goalValue == idx,
                                                        onClick = { onDraftChange { it.copy(goalValue = idx, customNote = if (idx == 7) it.customNote else "") } },
                                                        tag = "photo_quote_deck_$idx"
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(10.dp))
                                            StudioTextField(
                                                label = "Custom Overlay Quote (optional)",
                                                value = draft.customNote,
                                                onValueChange = { v -> onDraftChange { it.copy(customNote = v, goalValue = 7) } },
                                                tag = "input_photo_quote"
                                            )
                                        }
                                    }

                                    WidgetCustomFieldType.CUSTOM_QUOTE -> {
                                        if (draft.widgetTypeId == "studio_quote_stoic" || draft.widgetTypeId == "studio_typewriter_slip") {
                                            Spacer(Modifier.height(12.dp))
                                            Text("QUOTE DECK", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = ext.mutedInk)
                                            Spacer(Modifier.height(6.dp))
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                items(WidgetCatalog.quoteDeckLabels.indices.toList()) { idx ->
                                                    val lbl = WidgetCatalog.quoteDeckLabels[idx]
                                                    StudioPillOption(
                                                        label = lbl,
                                                        selected = draft.goalValue == idx,
                                                        onClick = { onDraftChange { it.copy(goalValue = idx) } },
                                                        tag = "quote_deck_$idx"
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        Text("QUICK QUOTE STARTERS", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = ext.mutedInk)
                                        Spacer(Modifier.height(6.dp))
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(QuickQuoteStarters) { (q, author) ->
                                                StudioPillOption(
                                                    label = author,
                                                    selected = draft.customNote == q,
                                                    onClick = { onDraftChange { it.copy(customNote = q, customTitle = author, goalValue = 7) } },
                                                    tag = "quote_starter_${author.lowercase()}"
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        StudioTextField(
                                            label = "Custom Quote Text",
                                            value = draft.customNote,
                                            onValueChange = { v -> onDraftChange { it.copy(customNote = v, goalValue = 7) } },
                                            tag = "input_custom_quote"
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        StudioTextField(
                                            label = "Author / Signature",
                                            value = draft.customTitle,
                                            onValueChange = { v -> onDraftChange { it.copy(customTitle = v, goalValue = 7) } },
                                            tag = "input_quote_author"
                                        )
                                    }

                                    WidgetCustomFieldType.BUDS_LABEL -> {
                                        Spacer(Modifier.height(12.dp))
                                        StudioTextField(
                                            label = "Fallback Earphones / Buds Label",
                                            value = draft.customTitle,
                                            onValueChange = { v -> onDraftChange { it.copy(customTitle = v) } },
                                            tag = "input_buds_label"
                                        )
                                    }

                                    WidgetCustomFieldType.TIMEZONE -> {
                                        Spacer(Modifier.height(12.dp))
                                        Text("SECOND WORLD CITY", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.mutedInk)
                                        Spacer(Modifier.height(8.dp))
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(WidgetCatalog.curatedTimezones) { (tzId, cityLabel) ->
                                                StudioPillOption(
                                                    label = cityLabel,
                                                    selected = draft.timezoneId == tzId,
                                                    onClick = { onDraftChange { it.copy(timezoneId = tzId, customTitle = cityLabel) } },
                                                    tag = "tz_$cityLabel"
                                                )
                                            }
                                        }
                                    }

                                    WidgetCustomFieldType.COUNTDOWN_EVENT -> {
                                        Spacer(Modifier.height(12.dp))
                                        StudioTextField(
                                            label = "Event Title",
                                            value = draft.customTitle,
                                            onValueChange = { v -> onDraftChange { it.copy(customTitle = v) } },
                                            tag = "input_event_title"
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        val daysFromNow = ((draft.targetEpochMillis - System.currentTimeMillis()) / 86_400_000L).toInt().coerceAtLeast(1)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf(7 to "+7D", 30 to "+30D", 90 to "+90D", 365 to "+1Y").forEach { (d, lbl) ->
                                                StudioPillOption(
                                                    label = lbl,
                                                    selected = daysFromNow == d,
                                                    onClick = {
                                                        onDraftChange { it.copy(targetEpochMillis = System.currentTimeMillis() + d * 86_400_000L) }
                                                    },
                                                    tag = "countdown_preset_$d",
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        StudioStepperRow(
                                            label = "DAYS FROM TODAY",
                                            valueLabel = "$daysFromNow DAYS",
                                            onDecrement = {
                                                val next = (daysFromNow - 1).coerceAtLeast(1)
                                                onDraftChange { it.copy(targetEpochMillis = System.currentTimeMillis() + next * 86_400_000L) }
                                            },
                                            onIncrement = {
                                                val next = (daysFromNow + 1).coerceAtMost(3650)
                                                onDraftChange { it.copy(targetEpochMillis = System.currentTimeMillis() + next * 86_400_000L) }
                                            }
                                        )
                                    }

                                    WidgetCustomFieldType.NOTE_TEXT -> {
                                        Spacer(Modifier.height(12.dp))
                                        StudioTextField(
                                            label = "Header Label",
                                            value = draft.customTitle,
                                            onValueChange = { v -> onDraftChange { it.copy(customTitle = v) } },
                                            tag = "input_note_title"
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        StudioTextField(
                                            label = "Memo Text",
                                            value = draft.customNote,
                                            onValueChange = { v -> onDraftChange { it.copy(customNote = v) } },
                                            tag = "input_note_body"
                                        )
                                    }

                                    WidgetCustomFieldType.CHECKLIST_ITEMS -> {
                                        Spacer(Modifier.height(12.dp))
                                        StudioTextField(
                                            label = "List Heading",
                                            value = draft.customTitle,
                                            onValueChange = { v -> onDraftChange { it.copy(customTitle = v) } },
                                            tag = "input_checklist_title"
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        StudioTextField(
                                            label = "3 Tasks (separate with |)",
                                            value = draft.customNote,
                                            onValueChange = { v -> onDraftChange { it.copy(customNote = v) } },
                                            tag = "input_checklist_items"
                                        )
                                    }

                                    WidgetCustomFieldType.POMODORO_MINUTES -> {
                                        Spacer(Modifier.height(12.dp))
                                        Text("FOCUS SESSION LENGTH", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.mutedInk)
                                        Spacer(Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf(15, 25, 45, 60).forEach { mins ->
                                                StudioPillOption(
                                                    label = "${mins}M",
                                                    selected = draft.goalValue == mins,
                                                    onClick = {
                                                        onDraftChange {
                                                            it.copy(goalValue = mins, timerDurationSec = mins * 60, isTimerRunning = false)
                                                        }
                                                    },
                                                    tag = "pomo_$mins",
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }

                                    WidgetCustomFieldType.HABIT_GOAL,
                                    WidgetCustomFieldType.TALLY_LABEL,
                                    WidgetCustomFieldType.FOCUS_WORD,
                                    WidgetCustomFieldType.READING_BOOK,
                                    WidgetCustomFieldType.SLEEP_TARGET -> {
                                        Spacer(Modifier.height(12.dp))
                                        StudioTextField(
                                            label = when (spec.customFieldType) {
                                                WidgetCustomFieldType.SLEEP_TARGET -> "Target Bedtime (e.g. 23:00)"
                                                WidgetCustomFieldType.FOCUS_WORD -> "Daily Focus Word"
                                                WidgetCustomFieldType.READING_BOOK -> "Book Title"
                                                else -> "Custom Label"
                                            },
                                            value = draft.customTitle,
                                            onValueChange = { v -> onDraftChange { it.copy(customTitle = v) } },
                                            tag = "input_custom_title"
                                        )
                                        if (spec.customFieldType != WidgetCustomFieldType.FOCUS_WORD) {
                                            Spacer(Modifier.height(10.dp))
                                            val step = if (spec.customFieldType == WidgetCustomFieldType.READING_BOOK) 20 else 1
                                            val minV = if (spec.customFieldType == WidgetCustomFieldType.READING_BOOK) 50 else 1
                                            val maxV = if (spec.customFieldType == WidgetCustomFieldType.READING_BOOK) 1200 else 28
                                            StudioStepperRow(
                                                label = when (spec.customFieldType) {
                                                    WidgetCustomFieldType.SLEEP_TARGET -> "SLEEP CYCLES"
                                                    WidgetCustomFieldType.READING_BOOK -> "TOTAL PAGES"
                                                    else -> "DAILY GOAL"
                                                },
                                                valueLabel = "${draft.goalValue}",
                                                onDecrement = { onDraftChange { it.copy(goalValue = (it.goalValue - step).coerceAtLeast(minV)) } },
                                                onIncrement = { onDraftChange { it.copy(goalValue = (it.goalValue + step).coerceAtMost(maxV)) } }
                                            )
                                        }
                                    }

                                    WidgetCustomFieldType.NONE -> {
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = spec.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.mutedInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // 5. FIXED BOTTOM ACTION BAR (SAVE + PIN TO HOME)
        // =========================================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ext.cardSurface)
                .border(1.dp, ext.hairline)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSave()
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("studio_save_btn")
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("SAVE", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
            }
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onPinToHome()
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ext.ink, contentColor = ext.canvas),
                modifier = Modifier
                    .weight(1.38f)
                    .height(48.dp)
                    .testTag("studio_pin_btn")
            ) {
                Icon(Icons.Default.PushPin, contentDescription = null, tint = ext.redAccent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("PIN TO HOME", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun InteractiveBehaviorCard(
    spec: WidgetSpec,
    onTestAction: () -> Unit
) {
    val ext = LocalDotGridColors.current
    val isConnectivity = spec.category == WidgetCategory.CONTROLS &&
        (spec.interactiveAction == WidgetInteractiveAction.OPEN_WIFI_PANEL ||
            spec.interactiveAction == WidgetInteractiveAction.OPEN_INTERNET_PANEL ||
            spec.interactiveAction == WidgetInteractiveAction.OPEN_BLUETOOTH_SETTINGS)

    StudioSectionCard(title = "LIVE TAP ACTION") {
        val actionLabel = when (spec.interactiveAction) {
            WidgetInteractiveAction.OPEN_WIFI_PANEL -> "TOGGLE WI-FI / QUICK PANEL"
            WidgetInteractiveAction.OPEN_BLUETOOTH_SETTINGS -> "ENABLE / CONTROL BLUETOOTH"
            WidgetInteractiveAction.OPEN_INTERNET_PANEL -> "TOGGLE INTERNET PANEL"
            WidgetInteractiveAction.OPEN_AUDIO_PANEL -> "TOGGLE MUTE & VOLUME HUD"
            WidgetInteractiveAction.TOGGLE_MEDIA_PLAY_PAUSE -> "PLAY / PAUSE MUSIC"
            WidgetInteractiveAction.TOGGLE_POMODORO -> "START / PAUSE FOCUS TIMER"
            WidgetInteractiveAction.INCREMENT_HYDRATION -> "+1 HYDRATION GLASS"
            WidgetInteractiveAction.TOGGLE_HABIT_TODAY -> "TOGGLE TODAY CHECK-IN"
            WidgetInteractiveAction.CYCLE_CHECKLIST -> "CHECK OFF NEXT TASK"
            WidgetInteractiveAction.INCREMENT_TALLY -> "+1 TALLY COUNT"
            WidgetInteractiveAction.CYCLE_MOOD -> "CYCLE MOOD STATE"
            WidgetInteractiveAction.NEXT_QUOTE -> "CYCLE NEXT QUOTE"
            WidgetInteractiveAction.TOGGLE_STOPWATCH -> "START / STOP STOPWATCH"
            WidgetInteractiveAction.INCREMENT_PAGE -> "+10 PAGES READ"
            WidgetInteractiveAction.TOGGLE_BREATHING -> "TOGGLE BREATHING PACER"
            WidgetInteractiveAction.NONE -> ""
        }

        Button(
            onClick = onTestAction,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ext.redAccent, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .testTag("studio_test_action_btn")
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(actionLabel, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp)
        }

        if (isConnectivity) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Note: On Android 10+, the OS blocks silent background Wi-Fi/Data/Bluetooth toggling for security, so this widget opens Android's native 1-tap floating toggle overlay right over your Home Screen.",
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedInk
            )
        }
    }
}

@Composable
private fun StudioSectionCard(
    title: String,
    icon: ImageVector? = null,
    content: @Composable () -> Unit
) {
    val ext = LocalDotGridColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(ext.cardSurface)
            .border(1.dp, ext.hairline, RoundedCornerShape(22.dp))
            .padding(15.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = ext.redAccent, modifier = Modifier.size(13.dp))
            } else {
                Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(ext.redAccent))
            }
            Spacer(Modifier.width(7.dp))
            Text(
                text = title,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = ext.mutedInk
            )
        }
        Spacer(Modifier.height(11.dp))
        content()
    }
}

@Composable
private fun StudioPillOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalDotGridColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) ext.ink else ext.pillSurface)
            .border(1.dp, if (selected) ext.ink else ext.hairline, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 10.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label.uppercase(Locale.US),
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = if (selected) ext.canvas else ext.ink,
            maxLines = 1
        )
    }
}

@Composable
private fun StudioSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onValueChange: (Float) -> Unit
) {
    val ext = LocalDotGridColors.current
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.mutedInk)
            Text(valueText, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.redAccent)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = ext.redAccent,
                activeTrackColor = ext.ink,
                inactiveTrackColor = ext.dotMatrix,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun StudioSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    val ext = LocalDotGridColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = ext.ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ext.mutedInk)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ext.canvas,
                checkedTrackColor = ext.ink,
                uncheckedThumbColor = ext.mutedInk,
                uncheckedTrackColor = ext.pillSurface
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun StudioTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    tag: String
) {
    val ext = LocalDotGridColors.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ext.ink,
            unfocusedBorderColor = ext.hairline,
            focusedTextColor = ext.ink,
            unfocusedTextColor = ext.ink,
            cursorColor = ext.redAccent
        ),
        modifier = Modifier.fillMaxWidth().testTag(tag)
    )
}

@Composable
private fun StudioStepperRow(
    label: String,
    valueLabel: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    val ext = LocalDotGridColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = ext.mutedInk)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(
                onClick = onDecrement,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ext.pillSurface)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = ext.ink, modifier = Modifier.size(18.dp))
            }
            Text(valueLabel, fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, color = ext.ink)
            IconButton(
                onClick = onIncrement,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ext.pillSurface)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase", tint = ext.ink, modifier = Modifier.size(18.dp))
            }
        }
    }
}
