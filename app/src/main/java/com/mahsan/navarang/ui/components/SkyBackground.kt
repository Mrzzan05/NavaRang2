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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.mahsan.navarang.ui.theme.SkyBottom
import com.mahsan.navarang.ui.theme.SkyMid
import com.mahsan.navarang.ui.theme.SkyTop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val LocalAmbientPhase = compositionLocalOf<State<Float>> { mutableFloatStateOf(0f) }

private data class GlassBubble(val x: Float, val speed: Int, val radiusDp: Float, val phase: Float, val tint: Color, val rimTint: Color)
private data class FloatingNote(val x: Float, val yBase: Float, val phase: Float, val scale: Float, val isBeamed: Boolean)
private data class TwinkleSparkle(val x: Float, val y: Float, val phase: Float, val sizeDp: Float, val color: Color)

private val RainbowArcColors = listOf(
    Color(0x20FF8A9B), Color(0x20FFD07B), Color(0x209CF0B8), Color(0x2089D4FF), Color(0x20C4A8FF)
)

@Composable
fun SkyBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val bubbles = remember {
        val tints = listOf(
            Color(0x30E0F4FF) to Color(0x888AD8FF),
            Color(0x30FFD9EC) to Color(0x88FFAEDB),
            Color(0x30E3D4FF) to Color(0x88C6A8FF),
            Color(0x30CFFFE7) to Color(0x887CEEC0),
            Color(0x30FFF4C2) to Color(0x88FFD970)
        )
        List(10) { i ->
            val (fill, rim) = tints[i % tints.size]
            GlassBubble(
                x = ((i * 41 + 9) % 94 + 3) / 100f,
                speed = 1 + (i % 3),
                radiusDp = 10f + ((i * 11) % 16),
                phase = ((i * 29) % 100) / 100f,
                tint = fill,
                rimTint = rim
            )
        }
    }
    val notes = remember {
        listOf(
            FloatingNote(0.05f, 0.56f, 0.0f, 1.0f, false),
            FloatingNote(0.11f, 0.42f, 0.35f, 0.85f, true),
            FloatingNote(0.89f, 0.39f, 0.18f, 1.05f, true),
            FloatingNote(0.95f, 0.55f, 0.62f, 0.9f, false)
        )
    }
    val sparkles = remember {
        listOf(
            TwinkleSparkle(0.14f, 0.16f, 0.00f, 7.5f, Color(0xFFFFF59D)),
            TwinkleSparkle(0.28f, 0.11f, 0.25f, 6.0f, Color(0xFFFFFFFF)),
            TwinkleSparkle(0.52f, 0.09f, 0.55f, 6.5f, Color(0xFFFFE57F)),
            TwinkleSparkle(0.73f, 0.14f, 0.78f, 7.0f, Color(0xFFFFFFFF)),
            TwinkleSparkle(0.86f, 0.21f, 0.40f, 6.0f, Color(0xFFFFD8EC)),
            TwinkleSparkle(0.38f, 0.23f, 0.12f, 5.5f, Color(0xFFCFFFE7))
        )
    }

    val transition = rememberInfiniteTransition(label = "liquidSkyRoot")
    val skyProgressState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(54_000, easing = LinearEasing), RepeatMode.Restart),
        label = "skyProgress"
    )
    val ambientPhaseState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3_200, easing = LinearEasing), RepeatMode.Restart),
        label = "ambientPhase"
    )
    val bgBrush = remember { Brush.verticalGradient(0f to SkyTop, 0.50f to SkyMid, 1f to SkyBottom) }

    CompositionLocalProvider(LocalAmbientPhase provides ambientPhaseState) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(bgBrush)
                .drawWithCache {
                    // Cache all static backdrop geometry & brushes once per size change!
                    val w = size.width
                    val h = size.height
                    val bandW = (h * 0.046f).coerceAtLeast(12.dp.toPx())
                    val baseRadius = w * 0.62f
                    val rainbowCenter = Offset(w * 0.50f, h * 1.06f)

                    val sunCenter = Offset(w * 0.07f, h * 0.13f)
                    val sunHaloR = (h * 0.20f).coerceIn(48.dp.toPx(), 96.dp.toPx())
                    val sunHaloBrush = Brush.radialGradient(
                        listOf(Color(0x55FFF59D), Color(0x22FFE082), Color.Transparent),
                        center = sunCenter,
                        radius = sunHaloR
                    )

                    val hillBackPath = Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, h * 0.90f)
                        cubicTo(w * 0.24f, h * 0.80f, w * 0.44f, h * 0.96f, w * 0.72f, h * 0.85f)
                        cubicTo(w * 0.86f, h * 0.80f, w * 0.95f, h * 0.86f, w, h * 0.89f)
                        lineTo(w, h)
                        close()
                    }
                    val hillFrontPath = Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, h * 0.94f)
                        cubicTo(w * 0.28f, h * 0.87f, w * 0.58f, h * 0.97f, w, h * 0.91f)
                        lineTo(w, h)
                        close()
                    }
                    val hillBackBrush = Brush.verticalGradient(
                        listOf(Color(0x52B8F2D8), Color(0x66D2F7E6)),
                        startY = h * 0.80f,
                        endY = h
                    )
                    val hillFrontBrush = Brush.verticalGradient(
                        listOf(Color(0x60A9ECCF), Color(0x78C8F5E0)),
                        startY = h * 0.86f,
                        endY = h
                    )

                    onDrawBehind {
                        drawCircle(sunHaloBrush, sunHaloR, sunCenter)
                        RainbowArcColors.forEachIndexed { idx, col ->
                            val r = baseRadius - idx * bandW * 0.92f
                            if (r > 0f) {
                                drawArc(
                                    color = col,
                                    startAngle = 195f,
                                    sweepAngle = 150f,
                                    useCenter = false,
                                    topLeft = Offset(rainbowCenter.x - r, rainbowCenter.y - r),
                                    size = Size(r * 2f, r * 2f),
                                    style = Stroke(width = bandW, cap = StrokeCap.Round)
                                )
                            }
                        }
                        drawPath(hillBackPath, hillBackBrush)
                        drawPath(hillFrontPath, hillFrontBrush)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val progress = skyProgressState.value
                val sway = ambientPhaseState.value * (2f * PI).toFloat()

                // Cheerful gently rotating sun in the upper-left corner (zero allocations)
                drawFriendlySun(
                    center = Offset(w * 0.07f, h * 0.13f),
                    radius = (h * 0.075f).coerceIn(18.dp.toPx(), 32.dp.toPx()),
                    angleDeg = progress * 360f * 2f
                )

                // Soft drifting clouds (zero Brush allocations)
                val cloudDrift = sin(sway * 0.5f) * 8.dp.toPx()
                val cloudDriftSlow = cos(sway * 0.35f) * 6.dp.toPx()
                drawSoftCloud(Offset(w * 0.06f + cloudDrift, h * 0.78f), 46.dp.toPx(), 0.42f)
                drawSoftCloud(Offset(w * 0.93f - cloudDrift, h * 0.64f), 50.dp.toPx(), 0.46f)
                drawSoftCloud(Offset(w * 0.27f + cloudDriftSlow, h * 0.15f), 28.dp.toPx(), 0.36f)
                drawSoftCloud(Offset(w * 0.78f - cloudDriftSlow, h * 0.17f), 32.dp.toPx(), 0.34f)

                // Gentle twinkling sky sparkles
                sparkles.forEach { sp ->
                    val tw = 0.45f + 0.55f * sin(sway + sp.phase * 6.283f)
                    val r = sp.sizeDp.dp.toPx() * (0.65f + 0.45f * tw)
                    drawFourPointStar(Offset(sp.x * w, sp.y * h), r, sp.color.copy(alpha = 0.25f + 0.55f * tw))
                }

                // Floating translucent musical notes
                notes.forEach { n ->
                    val dy = sin(sway + n.phase * 6.283f) * 6.dp.toPx()
                    drawTranslucentMusicNote(Offset(n.x * w, n.yBase * h + dy), 7.dp.toPx() * n.scale, n.isBeamed)
                }

                // Lightweight glass bubbles rising softly
                bubbles.forEach { b ->
                    val r = b.radiusDp.dp.toPx()
                    val p = (progress * b.speed * 1.4f + b.phase) % 1f
                    val y = h + r - p * (h + 2.4f * r)
                    val x = b.x * w + sin(p * 6.2831f * 2f + b.phase * 5f) * 11.dp.toPx()
                    drawLightweightBubble(Offset(x, y), r, b.tint, b.rimTint)
                }
            }
            content()
        }
    }
}

private fun DrawScope.drawFriendlySun(center: Offset, radius: Float, angleDeg: Float) {
    val rayColor = Color(0x99FFE066)
    rotate(angleDeg, center) {
        val rayInner = radius * 1.18f
        val rayOuter = radius * 1.50f
        val rayStroke = (radius * 0.18f).coerceAtLeast(2.2.dp.toPx())
        for (i in 0 until 8) {
            val a = i * (PI / 4.0)
            val dx = cos(a).toFloat()
            val dy = sin(a).toFloat()
            drawLine(
                color = rayColor,
                start = Offset(center.x + dx * rayInner, center.y + dy * rayInner),
                end = Offset(center.x + dx * rayOuter, center.y + dy * rayOuter),
                strokeWidth = rayStroke,
                cap = StrokeCap.Round
            )
        }
    }
    drawCircle(Color(0xCCFFD54F), radius, center)
    drawCircle(Color(0xEEFFF59D), radius * 0.78f, Offset(center.x - radius * 0.08f, center.y - radius * 0.08f))
    // Tiny cute smiling face
    val eyeR = radius * 0.095f
    drawCircle(Color(0xAA7B4800), eyeR, Offset(center.x - radius * 0.26f, center.y - radius * 0.06f))
    drawCircle(Color(0xAA7B4800), eyeR, Offset(center.x + radius * 0.26f, center.y - radius * 0.06f))
    drawCircle(Color(0x66FF8DA1), radius * 0.13f, Offset(center.x - radius * 0.42f, center.y + radius * 0.12f))
    drawCircle(Color(0x66FF8DA1), radius * 0.13f, Offset(center.x + radius * 0.42f, center.y + radius * 0.12f))
    drawArc(
        color = Color(0xAA7B4800),
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.22f, center.y - radius * 0.04f),
        size = Size(radius * 0.44f, radius * 0.30f),
        style = Stroke(width = (radius * 0.09f).coerceAtLeast(1.3.dp.toPx()), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawSoftCloud(center: Offset, radius: Float, alpha: Float) {
    val softOuter = Color.White.copy(alpha = alpha * 0.48f)
    val softInner = Color.White.copy(alpha = alpha * 0.85f)
    drawCircle(softOuter, radius * 1.05f, center)
    drawCircle(softOuter, radius * 0.80f, Offset(center.x - radius * 0.65f, center.y + radius * 0.14f))
    drawCircle(softOuter, radius * 0.74f, Offset(center.x + radius * 0.62f, center.y + radius * 0.18f))
    drawCircle(softInner, radius * 0.72f, Offset(center.x, center.y - radius * 0.06f))
    drawCircle(softInner, radius * 0.56f, Offset(center.x - radius * 0.52f, center.y + radius * 0.14f))
    drawCircle(softInner, radius * 0.52f, Offset(center.x + radius * 0.48f, center.y + radius * 0.16f))
}

private fun DrawScope.drawFourPointStar(center: Offset, r: Float, color: Color) {
    drawLine(color, Offset(center.x - r, center.y), Offset(center.x + r, center.y), (r * 0.28f).coerceAtLeast(1.2.dp.toPx()), StrokeCap.Round)
    drawLine(color, Offset(center.x, center.y - r), Offset(center.x, center.y + r), (r * 0.28f).coerceAtLeast(1.2.dp.toPx()), StrokeCap.Round)
    drawCircle(color, r * 0.28f, center)
}

private fun DrawScope.drawLightweightBubble(center: Offset, radius: Float, fillTint: Color, rimTint: Color) {
    drawCircle(fillTint, radius, center)
    drawCircle(rimTint, radius, center, style = Stroke(width = (radius * 0.09f).coerceAtLeast(1.2.dp.toPx())))
    val innerR = radius * 0.72f
    drawArc(
        color = Color.White.copy(alpha = 0.78f),
        startAngle = 205f,
        sweepAngle = 52f,
        useCenter = false,
        topLeft = Offset(center.x - innerR, center.y - innerR),
        size = Size(innerR * 2f, innerR * 2f),
        style = Stroke(width = (radius * 0.13f).coerceAtLeast(1.7.dp.toPx()), cap = StrokeCap.Round)
    )
    drawCircle(Color.White.copy(alpha = 0.55f), (radius * 0.11f).coerceAtLeast(1.4.dp.toPx()), Offset(center.x + radius * 0.40f, center.y + radius * 0.40f))
}

private fun DrawScope.drawTranslucentMusicNote(center: Offset, unit: Float, isBeamed: Boolean) {
    val noteColor = Color.White.copy(alpha = 0.46f)
    val stemW = (unit * 0.26f).coerceAtLeast(1.8.dp.toPx())
    if (isBeamed) {
        val leftHead = Offset(center.x - unit * 0.9f, center.y + unit * 0.7f)
        val rightHead = Offset(center.x + unit * 0.9f, center.y + unit * 0.45f)
        drawOval(noteColor, Offset(leftHead.x - unit * 0.6f, leftHead.y - unit * 0.42f), Size(unit * 1.2f, unit * 0.84f))
        drawOval(noteColor, Offset(rightHead.x - unit * 0.6f, rightHead.y - unit * 0.42f), Size(unit * 1.2f, unit * 0.84f))
        val leftTop = Offset(leftHead.x + unit * 0.48f, leftHead.y - unit * 2.1f)
        val rightTop = Offset(rightHead.x + unit * 0.48f, rightHead.y - unit * 2.1f)
        drawLine(noteColor, Offset(leftHead.x + unit * 0.48f, leftHead.y), leftTop, stemW, StrokeCap.Round)
        drawLine(noteColor, Offset(rightHead.x + unit * 0.48f, rightHead.y), rightTop, stemW, StrokeCap.Round)
        drawLine(noteColor, leftTop, rightTop, stemW * 1.45f, StrokeCap.Round)
    } else {
        val head = Offset(center.x, center.y + unit * 0.65f)
        drawOval(noteColor, Offset(head.x - unit * 0.62f, head.y - unit * 0.44f), Size(unit * 1.24f, unit * 0.88f))
        val top = Offset(head.x + unit * 0.48f, head.y - unit * 2.2f)
        drawLine(noteColor, Offset(head.x + unit * 0.48f, head.y), top, stemW, StrokeCap.Round)
        drawLine(noteColor, top, Offset(top.x + unit * 0.95f, top.y + unit * 0.55f), stemW * 1.25f, StrokeCap.Round)
    }
}
