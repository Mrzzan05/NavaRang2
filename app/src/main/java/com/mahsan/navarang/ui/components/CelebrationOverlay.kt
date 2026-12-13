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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.ui.theme.CoralEdge
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.OceanEdge
import com.mahsan.navarang.ui.theme.Sun
import kotlin.math.sin

private data class Confetti(
    val xFraction: Float,
    val speed: Int,
    val phase: Float,
    val sizeDp: Float,
    val color: Color,
    val sway: Float
)

/**
 * Full-screen "well done" card with falling confetti, bouncing stars and two big buttons.
 * Stays until the child taps a button, so nothing disappears before it is noticed.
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
            Color(0xFFFF6B6B), Color(0xFFFFC93C), Color(0xFF2FD39A),
            Color(0xFF38A8FF), Color(0xFF8B5CF6), Color(0xFFFF8FD1)
        )
        List(46) { i ->
            Confetti(
                xFraction = ((i * 53) % 100) / 100f,
                speed = 1 + (i % 3),
                phase = ((i * 31) % 100) / 100f,
                sizeDp = 6f + (i % 5) * 2f,
                color = palette[i % palette.size],
                sway = 6f + (i % 4) * 5f
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
        label = "confettiProgress"
    )

    val cardScale = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) {
        cardScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }

    // Three stars that pop in one after another.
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
            .background(Color(0x99231F4D))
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
                drawRect(color = c.color, topLeft = Offset(x, y), size = Size(s, s * 1.5f))
            }
        }

        Column(
            modifier = Modifier
                .scale(cardScale.value)
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Color.White)
                .padding(horizontal = 28.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("⭐", fontSize = 40.sp, modifier = Modifier.scale(star1.value))
                Text("🌟", fontSize = 58.sp, modifier = Modifier.scale(star2.value))
                Text("⭐", fontSize = 40.sp, modifier = Modifier.scale(star3.value))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message,
                color = Ink,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ChunkyButton(
                    label = "دوباره می‌زنم",
                    emoji = "🔁",
                    face = Ocean,
                    edge = OceanEdge,
                    onClick = onRepeat
                )
                ChunkyButton(
                    label = if (hasNext) "مرحله بعد" else "آهنگ‌ها",
                    emoji = if (hasNext) "➡️" else "🏠",
                    face = Mint,
                    edge = MintEdge,
                    onClick = onNext
                )
            }
        }
    }
}
