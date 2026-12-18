package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ExploreUiState
import com.example.ui.widgets.DotGridWidgetCard

private val groups = linkedMapOf(
    WidgetCategory.TIME to "Clocks", WidgetCategory.STUDIO to "Photos & quotes",
    WidgetCategory.SYSTEM to "Device", WidgetCategory.CONTROLS to "Controls",
    WidgetCategory.FOCUS to "Focus", WidgetCategory.WELLNESS to "Habits",
    WidgetCategory.NIGHTING to "Night"
)

@Composable
fun ExploreScreen(
    exploreState: ExploreUiState,
    snapshot: LiveSnapshot,
    currentSurfaceMode: AppSurfaceMode,
    onCycleSurfaceMode: () -> Unit,
    onCreate: () -> Unit,
    onCloseGallery: () -> Unit,
    onCategorySelected: (WidgetCategory?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onHelp: () -> Unit,
    onWidgetSelected: (WidgetSpec) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalDotGridColors.current
    val category = exploreState.selectedCategory
    val query = exploreState.searchQuery
    var size by rememberSaveable { mutableStateOf<WidgetGridSize?>(null) }
    var sizesOpen by remember { mutableStateOf(false) }
    val filtered = category != null || query.isNotEmpty() || size != null
    val reset = { size = null; onCloseGallery() }
    BackHandler(enabled = filtered, onBack = reset)
    val theme = when (currentSurfaceMode) {
        AppSurfaceMode.SYSTEM -> WidgetThemeMode.SYSTEM
        AppSurfaceMode.DARK -> WidgetThemeMode.DARK
        AppSurfaceMode.LIGHT -> WidgetThemeMode.LIGHT
        AppSurfaceMode.OLED_NIGHT -> WidgetThemeMode.OLED_NIGHT
    }
    // Rotate categories so the first viewport includes several kinds of widget.
    val catalog = remember {
        val sections = groups.keys.sortedBy { it == WidgetCategory.STUDIO }.map { group -> WidgetCatalog.allWidgets.filter { it.category == group } }
        (0 until sections.maxOf { it.size }).flatMap { index -> sections.mapNotNull { it.getOrNull(index) } }
    }
    val previews = remember(category, query, size) {
        val terms = query.trim().split(Regex("\\s+"))
        val matches = catalog.filter { spec ->
            val keywords = "${spec.name} ${spec.subtitle} ${spec.badgeTag} ${spec.category.displayName} ${groups[spec.category]}"
            (category == null || spec.category == category) && (size == null || spec.defaultSize == size) &&
                terms.all { keywords.contains(it, ignoreCase = true) }
        }
        // Pair small widgets so wide previews never leave half-empty rows on phones.
        val small = matches.filter { it.defaultSize == WidgetGridSize.SMALL_2X2 }.chunked(2)
        val full = matches.filter { it.defaultSize != WidgetGridSize.SMALL_2X2 }
        buildList<WidgetSpec> {
            repeat(maxOf(small.size, full.size)) { i ->
                full.getOrNull(i)?.let { add(it) }
                small.getOrNull(i)?.let { addAll(it) }
            }
        }
    }
    val grid = rememberLazyGridState()
    LaunchedEffect(query, category, size) {
        if (grid.firstVisibleItemIndex > 0) grid.scrollToItem(0)
    }
    Column(modifier.fillMaxSize().background(c.canvas)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            MatrixHeading("Widgets", Modifier.weight(1f))
            IconButton(onClick = onCycleSurfaceMode) {
                Icon(Icons.Default.Contrast, "Change theme, currently ${theme.label}", tint = c.ink)
            }
            IconButton(onClick = onHelp) { Icon(Icons.Outlined.HelpOutline, "Placement guide", tint = c.ink) }
        }
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(value = query, onValueChange = onSearchQueryChange, singleLine = true,
                modifier = Modifier.weight(1f).testTag("gallery_search"),
                placeholder = { Text("Search widgets", maxLines = 1) },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = if (query.isEmpty()) null else ({
                    IconButton(onClick = { onSearchQueryChange("") }) { Icon(Icons.Default.Close, "Clear search") }
                }),
                shape = CircleShape, colors = TextFieldDefaults.colors(
                    focusedContainerColor = c.cardSurface, unfocusedContainerColor = c.cardSurface,
                    focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                    unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent))
            Box {
                FilledIconButton(onClick = { sizesOpen = true }, modifier = Modifier.size(54.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = if (size == null) c.ink else SignalRed)) {
                    Icon(Icons.Default.Tune, "Filter by size", tint = if (size == null) c.canvas else androidx.compose.ui.graphics.Color.White)
                }
                DropdownMenu(expanded = sizesOpen, onDismissRequest = { sizesOpen = false }) {
                    (listOf<WidgetGridSize?>(null) + WidgetGridSize.entries).forEach { option ->
                        DropdownMenuItem(text = { Text(option?.label ?: "All sizes") },
                            trailingIcon = { if (size == option) Icon(Icons.Default.Check, null) },
                            onClick = { size = option; sizesOpen = false })
                    }
                }
            }
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf<WidgetCategory?>(null) + groups.keys) { group ->
                Choice(group?.let { groups.getValue(it) } ?: "All", category == group) { onCategorySelected(group) }
            }
        }
        LazyVerticalGrid(columns = GridCells.Adaptive(136.dp), state = grid,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                if (filtered) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${previews.size} results" + (size?.let { " · ${it.label}" } ?: ""),
                            Modifier.weight(1f), color = c.ink)
                        TextButton(onClick = reset) { Text("Clear filters", color = c.ink) }
                    }
                } else {
                    Row(Modifier.fillMaxWidth().testTag("create_widget").clip(RoundedCornerShape(26.dp)).background(c.ink)
                        .cosmicDotBackdrop(c.canvas.copy(alpha = 0.26f), !c.isLightMode)
                        .clickable(onClick = onCreate).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Build your own", color = c.canvas, style = MaterialTheme.typography.titleLarge)
                            Text("Combine widgets in one layout", color = c.canvas, style = MaterialTheme.typography.bodyMedium)
                        }
                        Box(Modifier.size(50.dp).background(SignalRed, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, null, tint = androidx.compose.ui.graphics.Color.White)
                        }
                    }
                }
            }
            if (previews.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                Text("No matches. Try a different name or clear the filters.", color = c.mutedInk)
            }
            items(previews, key = { it.typeId }, span = {
                GridItemSpan(if (it.defaultSize == WidgetGridSize.SMALL_2X2) 1 else minOf(2, maxLineSpan))
            }) { spec ->
                val config = remember(spec.typeId, theme, snapshot.settings.use24Hour) {
                    WidgetCatalog.createDefaultConfig(spec, theme, snapshot.settings.use24Hour)
                }
                val source = remember { MutableInteractionSource() }
                Column(Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)
                    .pressFeedback(source).clip(RoundedCornerShape(22.dp)).background(c.cardSurface)
                    .clickable(source, indication = null) { onWidgetSelected(spec) }.testTag("widget_card_${spec.typeId}").padding(8.dp)) {
                    DotGridWidgetCard(config, snapshot, Modifier.fillMaxWidth(), overrideTheme = theme)
                    Column(Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
                        Text(spec.name, style = MaterialTheme.typography.titleMedium, maxLines = 2,
                            overflow = TextOverflow.Ellipsis, color = c.ink)
                        Text("${spec.defaultSize.label}  /  Customize", fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp, color = c.mutedInk)
                    }
                }
            }
        }
    }
}
