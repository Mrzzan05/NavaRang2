package com.mahsan.navarang.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import com.mahsan.navarang.data.model.WorldTheme
import com.mahsan.navarang.ui.theme.SkyBottom
import com.mahsan.navarang.ui.theme.SkyMid
import com.mahsan.navarang.ui.theme.SkyTop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val LocalAmbientPhase = compositionLocalOf<State<Float>> { mutableFloatStateOf(0f) }

private data class AmbientParticle(val x: Float, val y: Float, val speed: Int, val radiusDp: Float, val phase: Float, val color: Color)
private data class SwimmingFish(val yFrac: Float, val speed: Float, val phase: Float, val sizeDp: Float, val bodyColor: Color, val finColor: Color, val goingRight: Boolean)

private val RainbowArcColors = listOf(
    Color(0x28FF7A93), Color(0x28FFCA60), Color(0x287BE8A8), Color(0x286AC8FF), Color(0x28B899FF)
)

/**
 * High-FPS 4-world storybook background (Sky, Ocean, Starry Night, Sunny Forest).
 * Static scenery is cached once in drawWithCache; animated particles allocate zero Brushes/Lists per frame!
 */
@Composable
fun SkyBackground(
    worldTheme: WorldTheme = WorldTheme.SKY,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val particles = remember {
        val cols = listOf(Color(0xFFFFF59D), Color(0xFFFFFFFF), Color(0xFFFFD8EC), Color(0xFFCFFFE7), Color(0xFFB3E5FC))
        List(10) { i ->
            AmbientParticle(
                x = ((i * 37 + 11) % 92 + 4) / 100f,
                y = ((i * 29 + 18) % 68 + 14) / 100f,
                speed = 1 + (i % 2),
                radiusDp = 6f + ((i * 7) % 10),
                phase = ((i * 23) % 100) / 100f,
                color = cols[i % cols.size]
            )
        }
    }
    val fishes = remember {
        listOf(
            SwimmingFish(0.32f, 1.0f, 0.05f, 13f, Color(0xFFFF8A5B), Color(0xFFFFD166), true),
            SwimmingFish(0.47f, 0.8f, 0.48f, 11f, Color(0xFFFFD166), Color(0xFFFF6B9D), false),
            SwimmingFish(0.62f, 1.15f, 0.72f, 12f, Color(0xFFFF6B9D), Color(0xFFFFE082), true)
        )
    }

    val transition = rememberInfiniteTransition(label = "worldSkyRoot")
    val slowProgressState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(48_000, easing = LinearEasing), RepeatMode.Restart),
        label = "slowProgress"
    )
    val ambientPhaseState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3_200, easing = LinearEasing), RepeatMode.Restart),
        label = "ambientPhase"
    )

    CompositionLocalProvider(LocalAmbientPhase provides ambientPhaseState) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    when (worldTheme) {
                        WorldTheme.SKY -> {
                            val bg = Brush.verticalGradient(0f to SkyTop, 0.54f to SkyMid, 1f to SkyBottom)
                            val bandW = (h * 0.044f).coerceAtLeast(11.dp.toPx())
                            val baseRadius = w * 0.58f
                            val rainbowCenter = Offset(w * 0.50f, h * 1.08f)
                            val hillBack = Path().apply {
                                moveTo(0f, h); lineTo(0f, h * 0.89f)
                                cubicTo(w * 0.25f, h * 0.78f, w * 0.48f, h * 0.94f, w * 0.74f, h * 0.84f)
                                cubicTo(w * 0.88f, h * 0.79f, w * 0.96f, h * 0.85f, w, h * 0.88f)
                                lineTo(w, h); close()
                            }
                            val hillFront = Path().apply {
                                moveTo(0f, h); lineTo(0f, h * 0.93f)
                                cubicTo(w * 0.30f, h * 0.86f, w * 0.62f, h * 0.97f, w, h * 0.90f)
                                lineTo(w, h); close()
                            }
                            onDrawBehind {
                                drawRect(bg)
                                RainbowArcColors.forEachIndexed { idx, col ->
                                    val r = baseRadius - idx * bandW * 0.90f
                                    if (r > 0f) {
                                        drawArc(col, 195f, 150f, false, Offset(rainbowCenter.x - r, rainbowCenter.y - r), Size(r * 2f, r * 2f), style = Stroke(width = bandW, cap = StrokeCap.Round))
                                    }
                                }
                                drawPath(hillBack, Color(0xFF9EE8C2))
                                drawPath(hillFront, Color(0xFF7ADBA8))
                            }
                        }

                        WorldTheme.OCEAN -> {
                            val bg = Brush.verticalGradient(0f to Color(0xFF28B8E8), 0.52f to Color(0xFF1491C9), 1f to Color(0xFF0E68A3))
                            val ray1 = Path().apply {
                                moveTo(w * 0.14f, 0f); lineTo(w * 0.28f, 0f); lineTo(w * 0.16f, h * 0.86f); lineTo(w * 0.02f, h * 0.86f); close()
                            }
                            val ray2 = Path().apply {
                                moveTo(w * 0.62f, 0f); lineTo(w * 0.78f, 0f); lineTo(w * 0.64f, h * 0.86f); lineTo(w * 0.48f, h * 0.86f); close()
                            }
                            val sand = Path().apply {
                                moveTo(0f, h); lineTo(0f, h * 0.90f)
                                cubicTo(w * 0.28f, h * 0.84f, w * 0.65f, h * 0.96f, w, h * 0.88f)
                                lineTo(w, h); close()
                            }
                            onDrawBehind {
                                drawRect(bg)
                                drawPath(ray1, Color(0x16FFFFFF))
                                drawPath(ray2, Color(0x14A7F3FC))
                                drawPath(sand, Color(0xFF39C6BA))
                                // Playful colorful rounded corals along the seabed
                                drawCircle(Color(0xFFFF7AA2), 20.dp.toPx(), Offset(w * 0.08f, h * 0.92f))
                                drawCircle(Color(0xFFFFB74D), 16.dp.toPx(), Offset(w * 0.13f, h * 0.94f))
                                drawCircle(Color(0xFFA78BFA), 22.dp.toPx(), Offset(w * 0.91f, h * 0.91f))
                                drawCircle(Color(0xFFFF8A65), 15.dp.toPx(), Offset(w * 0.86f, h * 0.94f))
                            }
                        }

                        WorldTheme.NIGHT -> {
                            val bg = Brush.verticalGradient(0f to Color(0xFF1E1B5E), 0.55f to Color(0xFF362D8A), 1f to Color(0xFF4F46A8))
                            val hillBack = Path().apply {
                                moveTo(0f, h); lineTo(0f, h * 0.89f)
                                cubicTo(w * 0.30f, h * 0.80f, w * 0.62f, h * 0.95f, w, h * 0.85f)
                                lineTo(w, h); close()
                            }
                            val hillFront = Path().apply {
                                moveTo(0f, h); lineTo(0f, h * 0.93f)
                                cubicTo(w * 0.32f, h * 0.88f, w * 0.68f, h * 0.98f, w, h * 0.91f)
                                lineTo(w, h); close()
                            }
                            onDrawBehind {
                                drawRect(bg)
                                drawPath(hillBack, Color(0xFF2B236E))
                                drawPath(hillFront, Color(0xFF201A56))
                            }
                        }

                        WorldTheme.FOREST -> {
                            val bg = Brush.verticalGradient(0f to Color(0xFF8EE3FF), 0.55f to Color(0xFFCFF8E2), 1f to Color(0xFFE9FCD8))
                            val meadowBack = Path().apply {
                                moveTo(0f, h); lineTo(0f, h * 0.84f)
                                cubicTo(w * 0.25f, h * 0.74f, w * 0.58f, h * 0.90f, w, h * 0.80f)
                                lineTo(w, h); close()
                            }
                            val meadowFront = Path().apply {
                                moveTo(0f, h); lineTo(0f, h * 0.91f)
                                cubicTo(w * 0.32f, h * 0.85f, w * 0.68f, h * 0.96f, w, h * 0.88f)
                                lineTo(w, h); close()
                            }
                            onDrawBehind {
                                drawRect(bg)
                                drawPath(meadowBack, Color(0xFF7AD67E))
                                // Cute storybook round trees on side horizons
                                drawStorybookTree(Offset(w * 0.06f, h * 0.83f), 32.dp.toPx(), Color(0xFF45B35C))
                                drawStorybookTree(Offset(w * 0.94f, h * 0.81f), 36.dp.toPx(), Color(0xFF39A652))
                                drawPath(meadowFront, Color(0xFF5CC668))
                                // Tiny colorful meadow wildflowers
                                drawCircle(Color(0xFFFFD54F), 4.dp.toPx(), Offset(w * 0.16f, h * 0.93f))
                                drawCircle(Color(0xFFFF80AB), 4.dp.toPx(), Offset(w * 0.28f, h * 0.95f))
                                drawCircle(Color(0xFFFFFFFF), 3.8.dp.toPx(), Offset(w * 0.74f, h * 0.94f))
                                drawCircle(Color(0xFFFFD54F), 4.dp.toPx(), Offset(w * 0.84f, h * 0.92f))
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val slow = slowProgressState.value
                val sway = ambientPhaseState.value * (2f * PI).toFloat()

                when (worldTheme) {
                    WorldTheme.SKY -> {
                        // Smiling sun tucked cleanly in open sky on the left below header!
                        drawFriendlySun(Offset(w * 0.045f, h * 0.34f), 20.dp.toPx(), slow * 360f * 2f)
                        val drift = sin(sway * 0.5f) * 8.dp.toPx()
                        drawSoftCloud(Offset(w * 0.08f + drift, h * 0.74f), 38.dp.toPx(), 0.50f)
                        drawSoftCloud(Offset(w * 0.93f - drift, h * 0.62f), 42.dp.toPx(), 0.52f)
                        particles.take(6).forEach { p ->
                            val prog = (slow * p.speed * 1.4f + p.phase) % 1f
                            val py = h + 14.dp.toPx() - prog * (h + 28.dp.toPx())
                            val px = p.x * w + sin(prog * 6.283f * 2f + p.phase * 4f) * 10.dp.toPx()
                            drawTinyBubble(Offset(px, py), p.radiusDp.dp.toPx(), p.color)
                        }
                    }

                    WorldTheme.OCEAN -> {
                        // Cute animated tropical fish gliding across the sea
                        fishes.forEach { fish ->
                            val raw = (slow * fish.speed * 2.4f + fish.phase) % 1f
                            val x = if (fish.goingRight) -30.dp.toPx() + raw * (w + 60.dp.toPx()) else w + 30.dp.toPx() - raw * (w + 60.dp.toPx())
                            val y = h * fish.yFrac + sin(sway + fish.phase * 6.283f) * 7.dp.toPx()
                            drawCuteFish(Offset(x, y), fish.sizeDp.dp.toPx(), fish.bodyColor, fish.finColor, fish.goingRight)
                        }
                        // Rising ocean bubbles
                        particles.forEach { p ->
                            val prog = (slow * (p.speed + 1) * 1.2f + p.phase) % 1f
                            val py = h + 12.dp.toPx() - prog * (h + 24.dp.toPx())
                            val px = p.x * w + sin(prog * 12.56f + p.phase * 5f) * 8.dp.toPx()
                            drawTinyBubble(Offset(px, py), (p.radiusDp * 0.85f).dp.toPx(), Color(0xFFB3F4FF))
                        }
                    }

                    WorldTheme.NIGHT -> {
                        // Glowing crescent moon tucked below top buttons
                        drawFriendlyMoon(Offset(w * 0.055f, h * 0.34f), 20.dp.toPx(), sin(sway) * 4f)
                        // Twinkling stars & drifting fireflies
                        particles.forEach { p ->
                            val tw = 0.35f + 0.65f * sin(sway + p.phase * 6.283f)
                            val sx = p.x * w
                            val sy = p.y * h * 0.78f
                            drawFourPointStar(Offset(sx, sy), (p.radiusDp * 0.55f).dp.toPx() * (0.7f + 0.35f * tw), p.color.copy(alpha = tw))
                        }
                        // Warm glowing fireflies near hills
                        for (k in 0 until 5) {
                            val a = sway * 0.8f + k * 1.3f
                            val fx = w * (0.14f + k * 0.18f) + cos(a) * 14.dp.toPx()
                            val fy = h * 0.78f + sin(a * 1.4f) * 10.dp.toPx()
                            val alpha = 0.45f + 0.50f * (0.5f + 0.5f * sin(a * 2f))
                            drawCircle(Color(0x55FFF176).copy(alpha = alpha * 0.5f), 8.dp.toPx(), Offset(fx, fy))
                            drawCircle(Color(0xFFFFF59D).copy(alpha = alpha), 3.dp.toPx(), Offset(fx, fy))
                        }
                    }

                    WorldTheme.FOREST -> {
                        drawFriendlySun(Offset(w * 0.945f, h * 0.34f), 19.dp.toPx(), slow * 360f * 2f)
                        // Cute fluttering pastel butterflies!
                        val bfCols = listOf(Color(0xFFFF80AB), Color(0xFFFFD54F), Color(0xFF80D8FF))
                        for (k in 0 until 3) {
                            val raw = (slow * (1.2f + k * 0.35f) + k * 0.33f) % 1f
                            val bx = if (k % 2 == 0) raw * w else (1f - raw) * w
                            val by = h * (0.34f + k * 0.16f) + sin(sway * 1.5f + k * 2f) * 12.dp.toPx()
                            val flap = 0.45f + 0.55f * sin(sway * 4f + k * 1.8f)
                            drawCuteButterfly(Offset(bx, by), 7.5.dp.toPx(), bfCols[k], flap)
                        }
                        particles.take(6).forEach { p ->
                            val tw = 0.4f + 0.6f * sin(sway + p.phase * 6.283f)
                            drawFourPointStar(Offset(p.x * w, p.y * h * 0.65f), 4.5.dp.toPx(), Color.White.copy(alpha = tw * 0.75f))
                        }
                    }
                }
            }
            content()
        }
    }
}

private fun DrawScope.drawStorybookTree(trunkBase: Offset, canopyR: Float, foliage: Color) {
    drawLine(Color(0xFF9C6644), Offset(trunkBase.x, trunkBase.y + canopyR * 0.9f), Offset(trunkBase.x, trunkBase.y - canopyR * 0.1f), canopyR * 0.30f, StrokeCap.Round)
    drawCircle(foliage, canopyR, Offset(trunkBase.x, trunkBase.y - canopyR * 0.55f))
    drawCircle(Color(0x33FFFFFF), canopyR * 0.45f, Offset(trunkBase.x - canopyR * 0.25f, trunkBase.y - canopyR * 0.85f))
}

private fun DrawScope.drawFriendlySun(center: Offset, radius: Float, angleDeg: Float) {
    val rayColor = Color(0xCCFFE066)
    rotate(angleDeg, center) {
        val rayInner = radius * 1.16f
        val rayOuter = radius * 1.46f
        val rayStroke = (radius * 0.18f).coerceAtLeast(2.2.dp.toPx())
        for (i in 0 until 8) {
            val a = i * (PI / 4.0)
            val dx = cos(a).toFloat()
            val dy = sin(a).toFloat()
            drawLine(rayColor, Offset(center.x + dx * rayInner, center.y + dy * rayInner), Offset(center.x + dx * rayOuter, center.y + dy * rayOuter), rayStroke, StrokeCap.Round)
        }
    }
    drawCircle(Color(0xFFFFD54F), radius, center)
    drawCircle(Color(0xFFFFF59D), radius * 0.76f, Offset(center.x - radius * 0.08f, center.y - radius * 0.08f))
    val eyeR = radius * 0.10f
    drawCircle(Color(0xFF6E3D00), eyeR, Offset(center.x - radius * 0.26f, center.y - radius * 0.06f))
    drawCircle(Color(0xFF6E3D00), eyeR, Offset(center.x + radius * 0.26f, center.y - radius * 0.06f))
    drawCircle(Color(0x88FF8DA1), radius * 0.13f, Offset(center.x - radius * 0.42f, center.y + radius * 0.12f))
    drawCircle(Color(0x88FF8DA1), radius * 0.13f, Offset(center.x + radius * 0.42f, center.y + radius * 0.12f))
    drawArc(Color(0xFF6E3D00), 20f, 140f, false, Offset(center.x - radius * 0.22f, center.y - radius * 0.04f), Size(radius * 0.44f, radius * 0.30f), style = Stroke(width = (radius * 0.09f).coerceAtLeast(1.3.dp.toPx()), cap = StrokeCap.Round))
}

private fun DrawScope.drawFriendlyMoon(center: Offset, radius: Float, tiltDeg: Float) {
    rotate(tiltDeg, center) {
        drawCircle(Color(0x44FFF59D), radius * 1.45f, center)
        drawCircle(Color(0xFFFFE57F), radius, center)
        // Cut crescent shadow matching night sky
        drawCircle(Color(0xFF28226E), radius * 0.80f, Offset(center.x + radius * 0.38f, center.y - radius * 0.22f))
        // Tiny cute eye & rosy cheek on crescent curve
        drawCircle(Color(0xFF5D3A00), radius * 0.09f, Offset(center.x - radius * 0.34f, center.y + radius * 0.02f))
        drawCircle(Color(0x99FF8DA1), radius * 0.12f, Offset(center.x - radius * 0.44f, center.y + radius * 0.22f))
    }
}

private fun DrawScope.drawSoftCloud(center: Offset, radius: Float, alpha: Float) {
    val c = Color.White.copy(alpha = alpha)
    drawCircle(c, radius * 0.90f, center)
    drawCircle(c, radius * 0.68f, Offset(center.x - radius * 0.60f, center.y + radius * 0.14f))
    drawCircle(c, radius * 0.64f, Offset(center.x + radius * 0.56f, center.y + radius * 0.16f))
}

private fun DrawScope.drawCuteFish(center: Offset, r: Float, body: Color, fin: Color, goingRight: Boolean) {
    val dir = if (goingRight) 1f else -1f
    // Tail fin
    drawCircle(fin, r * 0.46f, Offset(center.x - dir * r * 1.05f, center.y - r * 0.24f))
    drawCircle(fin, r * 0.46f, Offset(center.x - dir * r * 1.05f, center.y + r * 0.24f))
    // Oval body
    drawOval(body, Offset(center.x - r * 0.95f, center.y - r * 0.64f), Size(r * 1.90f, r * 1.28f))
    // Cute eye
    drawCircle(Color.White, r * 0.24f, Offset(center.x + dir * r * 0.42f, center.y - r * 0.14f))
    drawCircle(Color(0xFF1E2952), r * 0.13f, Offset(center.x + dir * r * 0.46f, center.y - r * 0.14f))
}

private fun DrawScope.drawCuteButterfly(center: Offset, r: Float, color: Color, flap: Float) {
    val w = r * (0.55f + 0.55f * flap)
    drawOval(color, Offset(center.x - w * 1.2f, center.y - r * 0.9f), Size(w * 1.15f, r * 1.1f))
    drawOval(color, Offset(center.x + w * 0.05f, center.y - r * 0.9f), Size(w * 1.15f, r * 1.1f))
    drawOval(color.copy(alpha = 0.85f), Offset(center.x - w * 0.9f, center.y + r * 0.05f), Size(w * 0.85f, r * 0.85f))
    drawOval(color.copy(alpha = 0.85f), Offset(center.x + w * 0.05f, center.y + r * 0.05f), Size(w * 0.85f, r * 0.85f))
    drawLine(Color(0xFF4A3466), Offset(center.x, center.y - r * 0.7f), Offset(center.x, center.y + r * 0.7f), 2.dp.toPx(), StrokeCap.Round)
}

private fun DrawScope.drawFourPointStar(center: Offset, r: Float, color: Color) {
    drawLine(color, Offset(center.x - r, center.y), Offset(center.x + r, center.y), (r * 0.28f).coerceAtLeast(1.2.dp.toPx()), StrokeCap.Round)
    drawLine(color, Offset(center.x, center.y - r), Offset(center.x, center.y + r), (r * 0.28f).coerceAtLeast(1.2.dp.toPx()), StrokeCap.Round)
    drawCircle(color, r * 0.28f, center)
}

private fun DrawScope.drawTinyBubble(center: Offset, radius: Float, tint: Color) {
    drawCircle(tint.copy(alpha = 0.22f), radius, center)
    drawCircle(Color.White.copy(alpha = 0.58f), radius, center, style = Stroke(width = 1.4.dp.toPx()))
    drawCircle(Color.White.copy(alpha = 0.75f), (radius * 0.22f).coerceAtLeast(1.5.dp.toPx()), Offset(center.x - radius * 0.34f, center.y - radius * 0.34f))
}
