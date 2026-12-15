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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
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
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.SunEdge
import com.mahsan.navarang.ui.theme.ToyCream
import com.mahsan.navarang.ui.theme.WarmBrown
import com.mahsan.navarang.ui.util.AppStrings
import com.mahsan.navarang.ui.util.LocalAppLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

private data class Confetti(val xFraction: Float, val speed: Int, val phase: Float, val sizeDp: Float, val color: Color, val sway: Float, val spinDir: Float)

@Composable
fun CelebrationOverlay(
    message: String,
    hasNext: Boolean,
    isConcert: Boolean = false,
    isStarRain: Boolean = false,
    songId: String? = null,
    onNext: () -> Unit,
    onRepeat: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val confetti = remember {
        val palette = listOf(Color(0xFFFF6464), Color(0xFFFFCA3A), Color(0xFF28D59C), Color(0xFF33A6FF), Color(0xFF8B63F8), Color(0xFFFF8FD1))
        List(44) { i ->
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
    val progressState = transition.animateFloat(0f, 1f, infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart), label = "confettiProgress")

    val cardScale = remember { Animatable(0.65f) }
    val star1 = remember { Animatable(0f) }
    val star2 = remember { Animatable(0f) }
    val star3 = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        val bounce = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
        launch { cardScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)) }
        launch { delay(80L); star1.animateTo(1f, bounce) }
        launch { delay(200L); star2.animateTo(1f, bounce) }
        launch { delay(320L); star3.animateTo(1f, bounce) }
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
            val progress = progressState.value
            confetti.forEach { c ->
                val p = (progress * c.speed + c.phase) % 1f
                val s = c.sizeDp.dp.toPx()
                val x = c.xFraction * w + sin(p * 6.2831f * 3f) * c.sway.dp.toPx()
                val y = -s + p * (h + 2f * s)
                rotate(p * 360f * c.spinDir, Offset(x + s / 2f, y + s * 0.7f)) {
                    drawRoundRect(c.color, Offset(x, y), Size(s, s * 1.45f), CornerRadius(s * 0.35f))
                }
            }
        }

        LiquidGlassSurface(
            modifier = Modifier
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .graphicsLayer { scaleX = cardScale.value; scaleY = cardScale.value }
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(32.dp),
            elevation = 10.dp,
            borderWidth = 2.5.dp
        ) {
            Column(
                modifier = Modifier
                    .background(ToyCream)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                    GlossyStarIcon(true, animated = true, modifier = Modifier.size(46.dp).graphicsLayer { scaleX = star1.value; scaleY = star1.value })
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.graphicsLayer { scaleX = star2.value; scaleY = star2.value }) {
                        if (isStarRain) {
                            StarRainArcadeIcon(animated = true, modifier = Modifier.size(72.dp))
                        } else if (songId != null) {
                            SongMascotIcon(songId = songId, modifier = Modifier.size(72.dp), animated = true)
                            if (isConcert) {
                                ConcertCrownIcon(modifier = Modifier.size(34.dp).align(Alignment.TopCenter).offset(y = (-16).dp), animated = true)
                            } else {
                                GlossyStarIcon(true, withFace = true, animated = true, modifier = Modifier.size(30.dp).align(Alignment.TopEnd).offset(x = 6.dp, y = (-6).dp))
                            }
                        } else if (isConcert) {
                            ConcertCrownIcon(modifier = Modifier.size(72.dp), animated = true)
                        } else {
                            GlossyStarIcon(true, withFace = true, animated = true, modifier = Modifier.size(68.dp))
                        }
                    }
                    GlossyStarIcon(true, animated = true, modifier = Modifier.size(46.dp).graphicsLayer { scaleX = star3.value; scaleY = star3.value })
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = message, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    ChunkyButton(AppStrings.repeat(lang), Ocean, OceanEdge, icon = Icons.Rounded.Replay, height = 46.dp, fontSize = 14.sp, onClick = onRepeat)
                    when {
                        isStarRain -> ChunkyButton(AppStrings.songsBtn(lang), Mint, MintEdge, icon = Icons.Rounded.Home, height = 46.dp, fontSize = 14.5.sp, pulsing = true, onClick = onNext)
                        hasNext -> ChunkyButton(AppStrings.next(lang), Mint, MintEdge, icon = Icons.AutoMirrored.Rounded.ArrowForward, height = 46.dp, fontSize = 14.5.sp, pulsing = true, onClick = onNext)
                        !isConcert -> ChunkyButton(AppStrings.concertBtn(lang), Sun, SunEdge, iconContent = { ConcertCrownIcon(modifier = Modifier.size(24.dp), animated = true) }, contentColor = WarmBrown, height = 46.dp, fontSize = 14.5.sp, pulsing = true, onClick = onNext)
                        else -> ChunkyButton(AppStrings.songsBtn(lang), Mint, MintEdge, icon = Icons.Rounded.Home, height = 46.dp, fontSize = 14.5.sp, pulsing = true, onClick = onNext)
                    }
                }
            }
        }
    }
}
