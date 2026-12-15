package com.mahsan.navarang.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.mahsan.navarang.R
import com.mahsan.navarang.data.model.WorldTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val LocalAmbientPhase = compositionLocalOf<State<Float>> { mutableFloatStateOf(0f) }

private data class AmbientParticle(val x: Float, val y: Float, val speed: Int, val radiusDp: Float, val phase: Float, val color: Color)

fun WorldTheme.backgroundDrawableRes(): Int = when (this) {
    WorldTheme.SKY -> R.drawable.bg_world_sky
    WorldTheme.OCEAN -> R.drawable.bg_world_ocean
    WorldTheme.NIGHT -> R.drawable.bg_world_night
    WorldTheme.FOREST -> R.drawable.bg_world_forest
}

/**
 * Full-bleed illustrated Storybook World background (1 GPU textured quad = silky 120 FPS!)
 * layered with subtle zero-allocation magical ambient sparkles/bubbles/fireflies/butterflies.
 */
@Composable
fun SkyBackground(
    worldTheme: WorldTheme = WorldTheme.SKY,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val particles = remember {
        val cols = listOf(Color(0xFFFFF59D), Color(0xFFFFFFFF), Color(0xFFFFD8EC), Color(0xFFCFFFE7), Color(0xFFB3E5FC))
        List(8) { i ->
            AmbientParticle(
                x = ((i * 39 + 9) % 90 + 5) / 100f,
                y = ((i * 29 + 15) % 70 + 12) / 100f,
                speed = 1 + (i % 2),
                radiusDp = 5.5f + ((i * 5) % 8),
                phase = ((i * 23) % 100) / 100f,
                color = cols[i % cols.size]
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "worldSkyRoot")
    val slowProgressState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(42_000, easing = LinearEasing), RepeatMode.Restart),
        label = "slowProgress"
    )
    val ambientPhaseState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3_200, easing = LinearEasing), RepeatMode.Restart),
        label = "ambientPhase"
    )

    CompositionLocalProvider(LocalAmbientPhase provides ambientPhaseState) {
        Box(modifier = modifier.fillMaxSize()) {
            // 1. Painted illustrated storybook world backdrop (smooth crossfade when switching worlds)
            Crossfade(
                targetState = worldTheme,
                animationSpec = tween(420),
                label = "worldBackdropFade",
                modifier = Modifier.fillMaxSize()
            ) { theme ->
                Image(
                    painter = painterResource(theme.backgroundDrawableRes()),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 2. Ultra-lightweight ambient magical particles bringing the painting to life at 120 FPS
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val slow = slowProgressState.value
                val sway = ambientPhaseState.value * (2f * PI).toFloat()

                when (worldTheme) {
                    WorldTheme.SKY -> {
                        particles.take(6).forEach { p ->
                            val prog = (slow * p.speed * 1.4f + p.phase) % 1f
                            val py = h + 14.dp.toPx() - prog * (h + 28.dp.toPx())
                            val px = p.x * w + sin(prog * 12.56f + p.phase * 4f) * 10.dp.toPx()
                            drawTinyBubble(Offset(px, py), p.radiusDp.dp.toPx(), p.color)
                        }
                        for (k in 0 until 4) {
                            val tw = 0.35f + 0.65f * sin(sway + k * 1.7f)
                            drawFourPointStar(
                                Offset(w * (0.15f + k * 0.24f), h * (0.18f + (k % 2) * 0.14f)),
                                5.5.dp.toPx() * (0.7f + 0.3f * tw),
                                Color(0xFFFFFCE0).copy(alpha = tw * 0.8f)
                            )
                        }
                    }

                    WorldTheme.OCEAN -> {
                        particles.forEach { p ->
                            val prog = (slow * (p.speed + 1) * 1.25f + p.phase) % 1f
                            val py = h + 12.dp.toPx() - prog * (h + 24.dp.toPx())
                            val px = p.x * w + sin(prog * 12.56f + p.phase * 5f) * 9.dp.toPx()
                            drawTinyBubble(Offset(px, py), (p.radiusDp * 0.9f).dp.toPx(), Color(0xFFB3F4FF))
                        }
                    }

                    WorldTheme.NIGHT -> {
                        particles.forEach { p ->
                            val tw = 0.28f + 0.72f * sin(sway + p.phase * 6.283f)
                            drawFourPointStar(
                                Offset(p.x * w, p.y * h * 0.68f),
                                (p.radiusDp * 0.60f).dp.toPx() * (0.7f + 0.35f * tw),
                                p.color.copy(alpha = tw)
                            )
                        }
                        // Floating warm golden fireflies near bottom meadow
                        for (k in 0 until 5) {
                            val a = sway * 0.75f + k * 1.35f
                            val fx = w * (0.14f + k * 0.18f) + cos(a) * 16.dp.toPx()
                            val fy = h * 0.80f + sin(a * 1.3f) * 11.dp.toPx()
                            val alpha = 0.45f + 0.50f * (0.5f + 0.5f * sin(a * 2f))
                            drawCircle(Color(0x55FFF176).copy(alpha = alpha * 0.55f), 8.5.dp.toPx(), Offset(fx, fy))
                            drawCircle(Color(0xFFFFF59D).copy(alpha = alpha), 3.dp.toPx(), Offset(fx, fy))
                        }
                    }

                    WorldTheme.FOREST -> {
                        val bfCols = listOf(Color(0xFFFF80AB), Color(0xFFFFD54F), Color(0xFF80D8FF))
                        for (k in 0 until 3) {
                            val raw = (slow * (1.25f + k * 0.32f) + k * 0.33f) % 1f
                            val bx = if (k % 2 == 0) raw * w else (1f - raw) * w
                            val by = h * (0.28f + k * 0.18f) + sin(sway * 1.4f + k * 2f) * 12.dp.toPx()
                            val flap = 0.45f + 0.55f * sin(sway * 4f + k * 1.8f)
                            drawCuteButterfly(Offset(bx, by), 7.5.dp.toPx(), bfCols[k], flap)
                        }
                        // Soft sunlit forest dust sparkles
                        particles.take(6).forEach { p ->
                            val tw = 0.35f + 0.65f * sin(sway + p.phase * 6.283f)
                            drawFourPointStar(
                                Offset(p.x * w, p.y * h * 0.65f),
                                4.8.dp.toPx(),
                                Color(0xFFFFFDE0).copy(alpha = tw * 0.78f)
                            )
                        }
                    }
                }
            }

            // 3. Foreground UI content
            content()
        }
    }
}

private fun DrawScope.drawCuteButterfly(center: Offset, r: Float, color: Color, flap: Float) {
    val w = r * (0.55f + 0.55f * flap)
    drawOval(color, Offset(center.x - w * 1.2f, center.y - r * 0.9f), androidx.compose.ui.geometry.Size(w * 1.15f, r * 1.1f))
    drawOval(color, Offset(center.x + w * 0.05f, center.y - r * 0.9f), androidx.compose.ui.geometry.Size(w * 1.15f, r * 1.1f))
    drawOval(color.copy(alpha = 0.85f), Offset(center.x - w * 0.9f, center.y + r * 0.05f), androidx.compose.ui.geometry.Size(w * 0.85f, r * 0.85f))
    drawOval(color.copy(alpha = 0.85f), Offset(center.x + w * 0.05f, center.y + r * 0.05f), androidx.compose.ui.geometry.Size(w * 0.85f, r * 0.85f))
    drawLine(Color(0xFF4A3466), Offset(center.x, center.y - r * 0.7f), Offset(center.x, center.y + r * 0.7f), 2.dp.toPx(), StrokeCap.Round)
}

private fun DrawScope.drawFourPointStar(center: Offset, r: Float, color: Color) {
    drawLine(color, Offset(center.x - r, center.y), Offset(center.x + r, center.y), (r * 0.28f).coerceAtLeast(1.2.dp.toPx()), StrokeCap.Round)
    drawLine(color, Offset(center.x, center.y - r), Offset(center.x, center.y + r), (r * 0.28f).coerceAtLeast(1.2.dp.toPx()), StrokeCap.Round)
    drawCircle(color, r * 0.28f, center)
}

private fun DrawScope.drawTinyBubble(center: Offset, radius: Float, tint: Color) {
    drawCircle(tint.copy(alpha = 0.24f), radius, center)
    drawCircle(Color.White.copy(alpha = 0.62f), radius, center, style = Stroke(width = 1.4.dp.toPx()))
    drawCircle(Color.White.copy(alpha = 0.80f), (radius * 0.22f).coerceAtLeast(1.5.dp.toPx()), Offset(center.x - radius * 0.34f, center.y - radius * 0.34f))
}
