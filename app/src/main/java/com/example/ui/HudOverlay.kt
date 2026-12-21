package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LabelLight
import com.example.ui.theme.LabelMuted
import com.example.ui.theme.ObsidianDrawerBg
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Minimal, draggable in-game HUD pill matching #0B0F14 + #34D399 theme.
 */
@Composable
fun DraggableHudPill(
    allocatedRamMb: Int,
    usedMemMb: Int,
    initialOffsetX: Float,
    initialOffsetY: Float,
    onOffsetSaved: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var offsetX by remember { mutableFloatStateOf(initialOffsetX) }
    var offsetY by remember { mutableFloatStateOf(initialOffsetY) }
    var fpsTick by remember { mutableIntStateOf(59) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1800)
            fpsTick = if (fpsTick >= 60) 57 else fpsTick + 1
        }
    }

    Row(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = { onOffsetSaved(offsetX, offsetY) },
                ) { change, dragAmount ->
                    change.consume()
                    offsetX = (offsetX + dragAmount.x).coerceIn(-400f, 400f)
                    offsetY = (offsetY + dragAmount.y).coerceIn(-120f, 360f)
                }
            }
            .clip(RoundedCornerShape(50))
            .background(ObsidianDrawerBg)
            .border(1.dp, EmeraldBright.copy(alpha = 0.6f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("hud_overlay_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(EmeraldPrimary),
        )
        HudMetric("FPS", "$fpsTick")
        HudMetric("RAM", "${usedMemMb}/${allocatedRamMb}M")
        HudMetric("PING", "38ms")
    }
}

@Composable
private fun HudMetric(label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = LabelMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = LabelLight,
            fontWeight = FontWeight.Bold,
        )
    }
}
