package com.mahsan.navarang.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.mahsan.navarang.ui.theme.SkyBottom
import com.mahsan.navarang.ui.theme.SkyMid
import com.mahsan.navarang.ui.theme.SkyTop
import kotlin.math.PI
import kotlin.math.sin

private data class GlassBubble(
    val x: Float,
    val speed: Int,
    val radiusDp: Float,
    val phase: Float,
    val tint: Color
)

private data class FloatingNote(
    val x: Float,
    val yBase: Float,
    val phase: Float,
    val scale: Float,
    val isBeamed: Boolean
)

/**
 * Luminous Liquid Glass sky with a soft pastel rainbow arc, fluffy drifting clouds,
 * iridescent glass soap bubbles, and gentle translucent music notes.
 * Drawn purely in the Canvas draw phase so animations stay silky smooth.
 */
@Composable
fun SkyBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bubbles = remember {
        val tints = listOf(
            Color(0xFFE0F4FF),
            Color(0xFFFFD9EC),
            Color(0xFFE3D4FF),
            Color(0xFFCFFFE7),
            Color(0xFFFFF4C2),
            Color(0xFFD6EEFF)
        )
        List(14) { i ->
            GlassBubble(
                x = ((i * 41 + 9) % 94 + 3) / 100f,
                speed = 1 + (i % 3),
                radiusDp = 11f + ((i * 11) % 20),
                phase = ((i * 29) % 100) / 100f,
                tint = tints[i % tints.size]
            )
        }
    }

    val notes = remember {
        listOf(
            FloatingNote(0.06f, 0.56f, 0.0f, 1.0f, false),
            FloatingNote(0.11f, 0.44f, 0.35f, 0.85f, true),
            FloatingNote(0.89f, 0.40f, 0.18f, 1.05f, true),
            FloatingNote(0.94f, 0.55f, 0.62f, 0.9f, false),
            FloatingNote(0.82f, 0.88f, 0.48f, 0.85f, true)
        )
    }

    val transition = rememberInfiniteTransition(label = "liquidSky")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(52_000, easing = LinearEasing), RepeatMode.Restart),
        label = "skyProgress"
    )
    val sway by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(7_000, easing = LinearEasing), RepeatMode.Restart),
        label = "skySway"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to SkyTop,
                    0.52f to SkyMid,
                    1f to SkyBottom
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawSoftRainbow(w, h)

            val cloudDrift = sin(sway) * 8.dp.toPx()
            drawFluffyCloud(Offset(w * 0.05f + cloudDrift, h * 0.80f), 58.dp.toPx(), 0.42f)
            drawFluffyCloud(Offset(w * 0.93f - cloudDrift, h * 0.66f), 64.dp.toPx(), 0.48f)
            drawFluffyCloud(Offset(w * 0.96f + cloudDrift * 0.6f, h * 0.86f), 52.dp.toPx(), 0.38f)

            notes.forEach { n ->
                val dy = sin(sway + n.phase * 6.283f) * 7.dp.toPx()
                drawTranslucentMusicNote(
                    center = Offset(n.x * w, n.yBase * h + dy),
                    unit = 7.dp.toPx() * n.scale,
                    isBeamed = n.isBeamed
                )
            }

            bubbles.forEach { b ->
                val r = b.radiusDp.dp.toPx()
                val p = (progress * b.speed * 1.6f + b.phase) % 1f
                val y = h + r - p * (h + 2.4f * r)
                val x = b.x * w + sin(p * 6.2831f * 2f + b.phase * 5f) * 14.dp.toPx()
                drawIridescentBubble(Offset(x, y), r, b.tint)
            }
        }
        content()
    }
}

private fun DrawScope.drawSoftRainbow(w: Float, h: Float) {
    val rainbowColors = listOf(
        Color(0x18FF8A9B),
        Color(0x18FFD07B),
        Color(0x189CF0B8),
        Color(0x1889D4FF),
        Color(0x18C4A8FF)
    )
    val bandW = (h * 0.045f).coerceAtLeast(12.dp.toPx())
    val baseRadius = w * 0.62f
    val center = Offset(w * 0.50f, h * 1.05f)
    rainbowColors.forEachIndexed { idx, col ->
        val r = baseRadius - idx * bandW * 0.92f
        if (r > 0f) {
            drawArc(
                color = col,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(center.x - r, center.y - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = bandW, cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawFluffyCloud(center: Offset, radius: Float, alpha: Float) {
    val brush = Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = alpha), Color.White.copy(alpha = 0f)),
        center = center,
        radius = radius * 1.6f
    )
    drawCircle(brush = brush, radius = radius * 1.1f, center = center)
    drawCircle(brush = brush, radius = radius * 0.85f, center = Offset(center.x - radius * 0.65f, center.y + radius * 0.12f))
    drawCircle(brush = brush, radius = radius * 0.78f, center = Offset(center.x + radius * 0.62f, center.y + radius * 0.16f))
    drawCircle(brush = brush, radius = radius * 0.72f, center = Offset(center.x + radius * 0.15f, center.y - radius * 0.35f))
}

private fun DrawScope.drawIridescentBubble(center: Offset, radius: Float, tint: Color) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.04f),
                tint.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.42f)
            ),
            center = Offset(center.x - radius * 0.2f, center.y - radius * 0.2f),
            radius = radius
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.82f),
                Color(0x88FFAEDB),
                Color(0x888AD8FF),
                Color.White.copy(alpha = 0.68f)
            ),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        ),
        radius = radius,
        center = center,
        style = Stroke(width = (radius * 0.08f).coerceAtLeast(1.2.dp.toPx()))
    )
    val innerR = radius * 0.74f
    drawArc(
        color = Color.White.copy(alpha = 0.78f),
        startAngle = 205f,
        sweepAngle = 52f,
        useCenter = false,
        topLeft = Offset(center.x - innerR, center.y - innerR),
        size = Size(innerR * 2f, innerR * 2f),
        style = Stroke(width = (radius * 0.13f).coerceAtLeast(1.8.dp.toPx()), cap = StrokeCap.Round)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.55f),
        radius = (radius * 0.11f).coerceAtLeast(1.5.dp.toPx()),
        center = Offset(center.x + radius * 0.42f, center.y + radius * 0.42f)
    )
}

private fun DrawScope.drawTranslucentMusicNote(center: Offset, unit: Float, isBeamed: Boolean) {
    val noteColor = Color.White.copy(alpha = 0.44f)
    val stemW = (unit * 0.26f).coerceAtLeast(1.8.dp.toPx())
    if (isBeamed) {
        val leftHead = Offset(center.x - unit * 0.9f, center.y + unit * 0.7f)
        val rightHead = Offset(center.x + unit * 0.9f, center.y + unit * 0.45f)
        drawOval(
            color = noteColor,
            topLeft = Offset(leftHead.x - unit * 0.6f, leftHead.y - unit * 0.42f),
            size = Size(unit * 1.2f, unit * 0.84f)
        )
        drawOval(
            color = noteColor,
            topLeft = Offset(rightHead.x - unit * 0.6f, rightHead.y - unit * 0.42f),
            size = Size(unit * 1.2f, unit * 0.84f)
        )
        val leftTop = Offset(leftHead.x + unit * 0.48f, leftHead.y - unit * 2.1f)
        val rightTop = Offset(rightHead.x + unit * 0.48f, rightHead.y - unit * 2.1f)
        drawLine(noteColor, Offset(leftHead.x + unit * 0.48f, leftHead.y), leftTop, stemW, StrokeCap.Round)
        drawLine(noteColor, Offset(rightHead.x + unit * 0.48f, rightHead.y), rightTop, stemW, StrokeCap.Round)
        drawLine(noteColor, leftTop, rightTop, stemW * 1.45f, StrokeCap.Round)
    } else {
        val head = Offset(center.x, center.y + unit * 0.65f)
        drawOval(
            color = noteColor,
            topLeft = Offset(head.x - unit * 0.62f, head.y - unit * 0.44f),
            size = Size(unit * 1.24f, unit * 0.88f)
        )
        val top = Offset(head.x + unit * 0.48f, head.y - unit * 2.2f)
        drawLine(noteColor, Offset(head.x + unit * 0.48f, head.y), top, stemW, StrokeCap.Round)
        drawLine(
            noteColor,
            top,
            Offset(top.x + unit * 0.95f, top.y + unit * 0.55f),
            stemW * 1.25f,
            StrokeCap.Round
        )
    }
}
