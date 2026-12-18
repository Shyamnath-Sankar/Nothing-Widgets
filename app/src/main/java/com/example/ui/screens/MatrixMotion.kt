package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalDotGridColors

internal const val TAP_MS = 120
internal const val PANEL_MS = 220

@Composable
internal fun Modifier.pressFeedback(source: MutableInteractionSource): Modifier {
    val pressed by source.collectIsPressedAsState()
    val scale = animateFloatAsState(if (pressed) 0.966f else 1f,
        tween(if (pressed) 75 else TAP_MS), label = "Press")
    return graphicsLayer { scaleX = scale.value; scaleY = scale.value }
}

// Only the draw pass reads the animation clock. No bitmap work during the reveal.
@Composable
internal fun CreateReveal(cancel: () -> Unit, open: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val latestOpen by rememberUpdatedState(open)
    val colors = LocalDotGridColors.current
    BackHandler(onBack = cancel)
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
        latestOpen()
    }
    Canvas(Modifier.fillMaxSize().testTag("create_reveal").pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) awaitPointerEvent().changes.forEach { it.consume() }
        }
    }) {
        val t = progress.value
        val spread = ((t - .15f) / .85f).coerceIn(0f, 1f)
        val fade = ((1f - t) * 6f).coerceIn(0f, 1f)
        drawRect(colors.canvas, alpha = .86f * (t * 5f).coerceAtMost(1f) * fade)
        val unit = 1.dp.toPx()
        fun tile(x: Float, y: Float, w: Float, h: Float, color: Color) {
            val width = (44f + (w - 44f) * spread) * unit
            val height = (44f + (h - 44f) * spread) * unit
            drawRoundRect(color,
                topLeft = center + Offset(x * spread * unit - width / 2, y * spread * unit - height / 2),
                size = Size(width, height), cornerRadius = CornerRadius((22f - 12f * spread) * unit),
                alpha = fade)
        }
        tile(31f, -16f, 54f, 26f, colors.ink)
        tile(31f, 16f, 54f, 26f, colors.mutedInk)
        tile(-31f, 0f, 54f, 58f, SignalRed)
        val origin = center - Offset(31f * spread * unit, 0f)
        for (i in -2..2) {
            drawCircle(Color.White, 1.6f * unit, origin + Offset(i * 5f * unit, 0f), alpha = fade)
            if (i != 0) drawCircle(Color.White, 1.6f * unit, origin + Offset(0f, i * 5f * unit), alpha = fade)
        }
    }
}

@Composable
internal fun PreviewPanel(visible: Boolean, content: @Composable () -> Unit) {
    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        enter = androidx.compose.animation.expandVertically(tween(PANEL_MS),
            expandFrom = androidx.compose.ui.Alignment.Top) + androidx.compose.animation.fadeIn(tween(160)),
        exit = androidx.compose.animation.shrinkVertically(tween(170),
            shrinkTowards = androidx.compose.ui.Alignment.Top) + androidx.compose.animation.fadeOut(tween(TAP_MS))
    ) {
        androidx.compose.foundation.layout.Column { content() }
    }
}
