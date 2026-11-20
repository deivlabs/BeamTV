package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.CursorState

@Composable
fun VirtualCursorOverlay(
    cursor: CursorState,
    visible: Boolean,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    val pulseRadius = remember { Animatable(0f) }
    val pulseAlpha = remember { Animatable(0f) }

    LaunchedEffect(cursor.clickPulseId) {
        if (cursor.clickPulseId > 0L) {
            pulseRadius.snapTo(8f)
            pulseAlpha.snapTo(0.85f)
            pulseRadius.animateTo(44f, animationSpec = tween(durationMillis = 260))
            pulseAlpha.animateTo(0f, animationSpec = tween(durationMillis = 220))
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val x = (cursor.normX * size.width).coerceIn(4f, size.width - 4f)
        val y = (cursor.normY * size.height).coerceIn(4f, size.height - 4f)
        val tip = Offset(x, y)

        if (pulseAlpha.value > 0.01f) {
            drawCircle(
                color = accentColor.copy(alpha = pulseAlpha.value),
                radius = pulseRadius.value,
                center = tip,
                style = Stroke(width = 3.dp.toPx())
            )
        }

        // Soft outer halo for 10-foot TV visibility on any bright or dark webpage
        drawCircle(
            color = accentColor.copy(alpha = 0.22f),
            radius = 18.dp.toPx(),
            center = tip
        )

        val arrowScale = 1.25f
        val path = Path().apply {
            moveTo(tip.x, tip.y)
            lineTo(tip.x, tip.y + 22f * arrowScale)
            lineTo(tip.x + 6f * arrowScale, tip.y + 17f * arrowScale)
            lineTo(tip.x + 11f * arrowScale, tip.y + 26f * arrowScale)
            lineTo(tip.x + 15f * arrowScale, tip.y + 24f * arrowScale)
            lineTo(tip.x + 10f * arrowScale, tip.y + 15f * arrowScale)
            lineTo(tip.x + 17f * arrowScale, tip.y + 14f * arrowScale)
            close()
        }

        // Dark outline for contrast over light pages
        drawPath(
            path = path,
            color = Color(0xFF0A0E17),
            style = Stroke(
                width = 4.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        // Bright pointer body
        drawPath(
            path = path,
            color = Color.White
        )
        // Accent tip dot
        drawCircle(
            color = accentColor,
            radius = 3.2.dp.toPx(),
            center = tip
        )
    }
}
