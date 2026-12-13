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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mahsan.navarang.ui.theme.SkyBottom
import com.mahsan.navarang.ui.theme.SkyMid
import com.mahsan.navarang.ui.theme.SkyTop
import kotlin.math.sin

private data class Bubble(
    val x: Float,
    val speed: Int,
    val radiusDp: Float,
    val phase: Float,
    val color: Color
)

/** Soft gradient sky with slowly rising pastel bubbles. Drawn only in the draw phase, so it is cheap. */
@Composable
fun SkyBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bubbles = remember {
        val palette = listOf(
            Color(0xFFFFFFFF), Color(0xFFFFD6E8), Color(0xFFFFF0A8),
            Color(0xFFC9F5DD), Color(0xFFD9CCFF), Color(0xFFBDE8FF)
        )
        List(16) { i ->
            Bubble(
                x = ((i * 37) % 100) / 100f,
                speed = 1 + (i % 3),
                radiusDp = 10f + ((i * 13) % 26),
                phase = ((i * 29) % 100) / 100f,
                color = palette[i % palette.size]
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "sky")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing), RepeatMode.Restart),
        label = "skyProgress"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyTop, SkyMid, SkyBottom)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            bubbles.forEach { b ->
                val r = b.radiusDp.dp.toPx()
                val p = (progress * b.speed * 2f + b.phase) % 1f
                val y = h + r - p * (h + 2f * r)
                val x = b.x * w + sin(p * 6.2831f * 2f) * 16.dp.toPx()
                drawCircle(color = b.color.copy(alpha = 0.45f), radius = r, center = Offset(x, y))
            }
        }
        content()
    }
}
