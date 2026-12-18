package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

internal val SignalRed = Color(0xFFC92922)

@Composable
internal fun MatrixHeading(title: String, modifier: Modifier = Modifier) {
    val c = LocalDotGridColors.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(SignalRed, CircleShape))
        Spacer(Modifier.width(10.dp))
        Text(title.uppercase(), fontFamily = DotMatrixFontFamily, fontSize = 30.sp,
            lineHeight = 34.sp, color = c.ink)
    }
}

@Composable
internal fun Choice(label: String, selected: Boolean, modifier: Modifier = Modifier, click: () -> Unit) {
    val c = LocalDotGridColors.current
    val fill by animateColorAsState(if (selected) c.ink else c.cardSurface, tween(TAP_MS), label = "Choice surface")
    val ink by animateColorAsState(if (selected) c.canvas else c.ink, tween(TAP_MS), label = "Choice label")
    val source = remember { MutableInteractionSource() }
    Box(modifier.pressFeedback(source).heightIn(min = 48.dp).clip(CircleShape).background(fill)
        .selectable(selected, interactionSource = source, indication = null, role = Role.Tab, onClick = click).padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center) {
        Text(label, color = ink, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
internal fun EditorTools(labels: List<String>, selected: Int, hint: String, preview: Boolean, toggle: () -> Unit, choose: (Int) -> Unit) {
    val c = LocalDotGridColors.current
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            labels.forEachIndexed { index, label ->
                Choice(label, index == selected, Modifier.weight(1f)) { choose(index) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(hint, Modifier.weight(1f), color = c.mutedInk, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = toggle) { Text(if (preview) "Hide preview" else "Preview", color = c.ink) }
        }
    }
}

@Composable
internal fun EditorActions(prefix: String, save: () -> Unit, pin: () -> Unit) {
    val c = LocalDotGridColors.current
    Row(Modifier.fillMaxWidth().background(c.cardSurface).navigationBarsPadding().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = save, modifier = Modifier.weight(1f).heightIn(min = 54.dp).testTag("${prefix}_save_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = c.pillSurface, contentColor = c.ink),
            contentPadding = PaddingValues(8.dp)) { Text("Save") }
        Button(onClick = pin, modifier = Modifier.weight(1.6f).heightIn(min = 54.dp).testTag("${prefix}_pin_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = SignalRed, contentColor = Color.White),
            contentPadding = PaddingValues(8.dp)) { Text("Pin to home", style = MaterialTheme.typography.titleMedium) }
    }
}
