package com.example.ui.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.model.LiveSnapshot
import com.example.model.WidgetConfig
import com.example.model.WidgetThemeMode
import com.example.ui.theme.LocalDotGridColors
import com.example.widget.HomeScreenBitmapRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Unified single-source-of-truth widget preview card.
 * - Hits synchronous ImageBitmap LRU cache on frame 0 (zero coroutine overhead & zero flicker while scrolling).
 * - Renders cache misses off the main thread (Dispatchers.Default) while retaining the previous frame
 *   during live Studio customization so slider drags feel instantaneous and silky smooth.
 */
private val previewSlots = Semaphore(2)

@Composable
fun DotGridWidgetCard(
    config: WidgetConfig,
    snapshot: LiveSnapshot,
    modifier: Modifier = Modifier,
    overrideTheme: WidgetThemeMode? = null,
    compactPreview: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current.applicationContext
    val ext = LocalDotGridColors.current
    val cornerDp = config.cornerRadiusDp.coerceIn(10, 32).dp
    val shape = RoundedCornerShape(cornerDp)
    val maxSidePx = if (compactPreview) 360 else 560

    val cacheKey = remember(config, snapshot, overrideTheme, maxSidePx) {
        HomeScreenBitmapRenderer.buildPreviewCacheKey(
            config = config,
            snapshot = snapshot,
            overrideTheme = overrideTheme,
            maxSidePx = maxSidePx
        )
    }

    val syncHit = remember(cacheKey) { HomeScreenBitmapRenderer.getCachedPreviewImage(cacheKey) }
    var renderedImage by remember(config.widgetTypeId, config.gridSize) {
        mutableStateOf<ImageBitmap?>(syncHit)
    }

    LaunchedEffect(cacheKey) {
        if (syncHit != null) {
            renderedImage = syncHit
            return@LaunchedEffect
        }
        // Skip obsolete slider positions and cards that leave the viewport immediately.
        if (renderedImage != null || compactPreview) kotlinx.coroutines.delay(24L)
        renderedImage = previewSlots.withPermit {
            withContext(Dispatchers.Default) {
                HomeScreenBitmapRenderer.getOrRenderCachedPreviewImage(
                    context = context, cacheKey = cacheKey, config = config, snapshot = snapshot,
                    overrideTheme = overrideTheme, maxSidePx = maxSidePx
                )
            }
        }
    }

    val displayImage = syncHit ?: renderedImage
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .aspectRatio(config.gridSize.aspectRatio)
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(color = ext.ink),
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (displayImage != null) {
            Image(
                bitmap = displayImage,
                contentDescription = config.customName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ext.insetSurface)
            )
        }
    }
}
