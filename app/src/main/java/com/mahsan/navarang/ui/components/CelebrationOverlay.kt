package com.mahsan.navarang.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.OceanEdge
import kotlin.math.sin

private data class Confetti(
    val xFraction: Float,
    val speed: Int,
    val phase: Float,
    val sizeDp: Float,
    val color: Color,
    val sway: Float,
    val spinDir: Float
)

/**
 * Full-screen Liquid Glass celebration card with falling glossy confetti,
 * three animated bouncing 3D smiling stars (zero emojis!), and two candy-glass buttons.
 */
@Composable
fun CelebrationOverlay(
    message: String,
    hasNext: Boolean,
    onNext: () -> Unit,
    onRepeat: () -> Unit
) {
    val confetti = remember {
        val palette = listOf(
            Color(0xFFFF6464), Color(0xFFFFCA3A), Color(0xFF28D59C),
            Color(0xFF33A6FF), Color(0xFF8B63F8), Color(0xFFFF8FD1)
        )
        List(52) { i ->
            Confetti(
                xFraction = ((i * 53) % 100) / 100f,
                speed = 1 + (i % 3),
                phase = ((i * 31) % 100) / 100f,
                sizeDp = 7f + (i % 5) * 2f,
                color = palette[i % palette.size],
                sway = 7f + (i % 4) * 5f,
                spinDir = if (i % 2 == 0) 1f else -1f
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "confettiProgress"
    )

    val cardScale = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) {
        cardScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }

    val star1 = remember { Animatable(0f) }
    val star2 = remember { Animatable(0f) }
    val star3 = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        val bounce = spring<Float>(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessLow)
        star1.animateTo(1f, bounce)
        star2.animateTo(1f, bounce)
        star3.animateTo(1f, bounce)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x88142752))
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            confetti.forEach { c ->
                val p = (progress * c.speed + c.phase) % 1f
                val s = c.sizeDp.dp.toPx()
                val x = c.xFraction * w + sin(p * 6.2831f * 3f) * c.sway.dp.toPx()
                val y = -s + p * (h + 2f * s)
                rotate(p * 360f * c.spinDir, Offset(x + s / 2f, y + s * 0.7f)) {
                    drawRoundRect(
                        color = c.color,
                        topLeft = Offset(x, y),
                        size = Size(s, s * 1.45f),
                        cornerRadius = CornerRadius(s * 0.35f)
                    )
                }
            }
        }

        LiquidGlassSurface(
            modifier = Modifier
                .scale(cardScale.value)
                .widthIn(max = 430.dp),
            shape = RoundedCornerShape(34.dp),
            elevation = 18.dp,
            borderWidth = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.65f))
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    GlossyStarIcon(
                        filled = true,
                        animated = true,
                        modifier = Modifier
                            .size(48.dp)
                            .scale(star1.value)
                    )
                    GlossyStarIcon(
                        filled = true,
                        withFace = true,
                        animated = true,
                        modifier = Modifier
                            .size(68.dp)
                            .scale(star2.value)
                    )
                    GlossyStarIcon(
                        filled = true,
                        animated = true,
                        modifier = Modifier
                            .size(48.dp)
                            .scale(star3.value)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = message,
                    color = Ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChunkyButton(
                        label = "دوباره می‌زنم",
                        icon = Icons.Rounded.Replay,
                        face = Ocean,
                        edge = OceanEdge,
                        onClick = onRepeat
                    )
                    ChunkyButton(
                        label = if (hasNext) "مرحله بعد" else "آهنگ‌ها",
                        icon = if (hasNext) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.Home,
                        face = Mint,
                        edge = MintEdge,
                        onClick = onNext
                    )
                }
            }
        }
    }
}
